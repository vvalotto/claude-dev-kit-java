package io.github.vvalotto.claudedevkit.install;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Configuración del kit en el proyecto. Conserva las claves que no conoce. */
final class ProjectConfig {

    private static final String PROFILE = "profile";
    private static final String LAYOUT = "module_layout";
    private static final JsonMapper JSON =
            JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

    private final Path file;
    private final ObjectNode data;

    private ProjectConfig(Path file, ObjectNode data) {
        this.file = file;
        this.data = data;
    }

    static ProjectConfig read(Path folder) throws IOException {
        Path file = folder.resolve("config.json");
        if (!Files.exists(file)) {
            return new ProjectConfig(file, JSON.createObjectNode());
        }
        try {
            if (JSON.readTree(Files.readString(file)) instanceof ObjectNode data) {
                return new ProjectConfig(file, data);
            }
        } catch (JacksonException error) {
            throw new KitException(file + " no es un JSON válido.", error);
        }
        throw new KitException(file + " tiene que ser un objeto JSON.");
    }

    /** Versión del kit instalada, o nula. */
    String version() {
        return text("version");
    }

    /** Perfil instalado, o nulo. */
    String profile() {
        return text(PROFILE);
    }

    /** División en módulos elegida, o nula. */
    String layout() {
        return text(LAYOUT);
    }

    /** Si nada cambió, conserva la fecha: quien clona el proyecto no genera una diferencia. */
    void write(String version, Instant now, Offer offer, Choice layout) throws IOException {
        ObjectNode before = data.deepCopy();
        data.put("version", version);
        data.put(PROFILE, offer.profile().id());
        data.put("profile_name", offer.profile().title());
        data.put("architecture_pattern", offer.architecture());
        if (layout == null) {
            data.remove(LAYOUT);
        } else {
            data.put(LAYOUT, layout.id());
        }
        if (data.equals(before) && data.has("installed_at")) {
            return;
        }
        data.put("installed_at", now.toString());
        Files.writeString(file, JSON.writeValueAsString(data) + "\n");
    }

    private String text(String key) {
        JsonNode value = data.path(key);
        return value.isString() ? value.asString() : null;
    }
}
