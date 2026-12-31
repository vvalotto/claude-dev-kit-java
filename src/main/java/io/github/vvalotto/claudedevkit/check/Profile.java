package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Perfil de un stack: rutas, umbrales sugeridos y guía de diseño. */
final class Profile {

    private static final String SKILL = ".claude/skills/implement-us/";
    private static final String FOLDER = SKILL + "customizations/";
    private static final String CONFIG = ".claude/config.json";
    private static final String METADATA = "profile_metadata";
    private static final String EXTENSION = ".json";
    private static final String MODULE = "{modulo}";

    /** Umbral que define cada métrica. */
    private static final Map<String, String> GATES =
            Map.of("cyclomatic_complexity", "max_per_function", "coverage", "min_percent");

    private final Path project;
    private final String name;
    private final JsonNode data;
    private final Findings findings = new Findings();

    private Profile(Path project, String name, JsonNode data) {
        this.project = project;
        this.name = name;
        this.data = data;
    }

    static String pathOf(String name) {
        return FOLDER + name + EXTENSION;
    }

    static Findings check(Path project, String name) {
        Profile profile = new Profile(project, name, readJson(project.resolve(pathOf(name))));
        profile.checkMetadata();
        profile.checkStructure();
        profile.checkRunner();
        profile.checkGates();
        profile.checkLayouts();
        profile.checkGuide();
        profile.checkActive();
        profile.checkAdapted();
        return profile.findings;
    }

    private void checkMetadata() {
        if (!name.equals(data.path(METADATA).path("name").asString(""))) {
            findings.error(METADATA + ".name debe ser «" + name + "»");
        }
        if (data.at("/variables/architecture_pattern/default").asString("").isEmpty()) {
            findings.warn("sin variables.architecture_pattern.default: se usa el valor general");
        }
    }

    private void checkStructure() {
        JsonNode structure = data.path("component_structure");
        if (structure.isEmpty()) {
            findings.error("falta component_structure: las rutas de cada tipo de componente");
        }
        ProjectFiles files = new ProjectFiles(project);
        for (Map.Entry<String, JsonNode> entry : structure.properties()) {
            JsonNode base = entry.getValue().path("base_path");
            String label = "component_structure." + entry.getKey();
            if (!base.isString()) {
                findings.error(label + " no define base_path");
                continue;
            }
            String layer = entry.getValue().path("layer").asString("");
            String path = inModule(label, layer, base.asString());
            if (!files.hasFolder(path)) {
                findings.warn(label + ": ninguna carpeta coincide con " + path);
            }
        }
    }

    /** Reemplaza {@code {modulo}} por el que le toca a la capa en la división activa. */
    private String inModule(String label, String layer, String path) {
        Path config = project.resolve(CONFIG);
        if (!path.contains(MODULE) || !Files.exists(config)) {
            return path;
        }
        String layout = readJson(config).path("module_layout").asString("");
        JsonNode modules = data.path("module_layouts").path("options").path(layout).path("modules");
        if (modules.isEmpty()) {
            return path;
        }
        if (!modules.has(layer)) {
            findings.error(
                    "%s: la división «%s» no dice en qué módulo va la capa «%s»"
                            .formatted(label, layout, layer));
            return path;
        }
        return path.replace(MODULE, modules.path(layer).asString(""));
    }

    private void checkRunner() {
        if (data.at("/test_framework_config/runner").asString("").isEmpty()) {
            findings.error("falta test_framework_config.runner");
        }
    }

    private void checkGates() {
        for (Map.Entry<String, JsonNode> gate : data.path("quality_gates").properties()) {
            String metric = gate.getKey();
            if (metric.startsWith("_")) {
                continue;
            }
            String threshold = GATES.get(metric);
            if (threshold == null) {
                findings.warn("quality_gates." + metric + ": métrica desconocida, se ignora");
            } else if (!gate.getValue().path(threshold).isNumber()) {
                findings.error(
                        "quality_gates.%s.%s debe ser un número".formatted(metric, threshold));
            }
        }
    }

    /** Divisiones en módulos que admite el perfil. Es opcional. */
    private void checkLayouts() {
        JsonNode layouts = data.path("module_layouts");
        if (layouts.isMissingNode()) {
            return;
        }
        String suggested = layouts.path("suggested").asString("");
        if (!layouts.path("options").has(suggested)) {
            findings.error("module_layouts.suggested debe ser una de module_layouts.options");
        }
    }

    private void checkGuide() {
        String guide = data.path("design_guide").asString("");
        if (guide.isEmpty()) {
            findings.error("falta design_guide: la guía de diseño del perfil");
        } else if (!Files.isRegularFile(project.resolve(SKILL + guide))) {
            findings.error("design_guide no existe: " + guide);
        }
    }

    private void checkActive() {
        Path config = project.resolve(CONFIG);
        if (!Files.exists(config)) {
            findings.warn(CONFIG + " no existe: /implement-us no sabrá qué perfil usar");
            return;
        }
        String active = readJson(config).path("profile").asString("");
        if (!name.equals(active)) {
            findings.error(CONFIG + " apunta a «" + active + "», no a «" + name + "»");
            return;
        }
        JsonNode options = data.path("module_layouts").path("options");
        String layout = readJson(config).path("module_layout").asString("");
        if (!options.isEmpty() && !options.has(layout)) {
            findings.error(
                    CONFIG + " define module_layout «" + layout + "», que el perfil no admite");
        }
    }

    /** Un perfil igual a otro es una copia que nadie adaptó. */
    private void checkAdapted() {
        JsonNode own = content(data);
        try (Stream<Path> files = Files.list(project.resolve(FOLDER))) {
            List<String> same =
                    files.map(file -> file.getFileName().toString())
                            .filter(file -> file.endsWith(EXTENSION))
                            .map(file -> file.substring(0, file.length() - EXTENSION.length()))
                            .filter(other -> !other.equals(name))
                            .filter(other -> own.equals(contentOf(other)))
                            .sorted()
                            .toList();
            same.forEach(other -> findings.warn("idéntico a " + other + ": no se adaptó nada"));
        } catch (IOException error) {
            throw new KitException("No se pudieron leer los perfiles: " + error, error);
        }
    }

    private JsonNode contentOf(String other) {
        return content(readJson(project.resolve(pathOf(other))));
    }

    private static JsonNode content(JsonNode profile) {
        ObjectNode content = ((ObjectNode) profile).deepCopy();
        List<String> metadata =
                content.propertyNames().stream()
                        .filter(key -> key.equals(METADATA) || key.startsWith("_"))
                        .toList();
        content.remove(metadata);
        return content;
    }

    private static JsonNode readJson(Path file) {
        try {
            JsonNode json = JsonMapper.shared().readTree(ProjectFiles.read(file));
            if (!json.isObject()) {
                throw new KitException(file + " tiene que ser un objeto JSON.");
            }
            return json;
        } catch (JacksonException error) {
            throw new KitException(file + " no es un JSON válido: " + error.getMessage(), error);
        }
    }
}
