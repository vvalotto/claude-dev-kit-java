package io.github.vvalotto.claudedevkit.maven;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Test que controla las capas, si el perfil activo lo exige. */
final class ArchitectureTest {

    private static final String CONFIG = ".claude/config.json";
    private static final String PROFILES = ".claude/skills/implement-us/customizations/";

    private ArchitectureTest() {}

    /** Nombre de la clase que pide el perfil activo. Vacío si no pide ninguna. */
    static Optional<String> requiredBy(Path project) {
        String profile = read(project.resolve(CONFIG)).path("profile").asString("");
        String name =
                read(project.resolve(PROFILES + profile + ".json"))
                        .at("/test_framework_config/architecture_test")
                        .asString("");
        return Optional.of(name).filter(value -> !value.isEmpty());
    }

    /** Busca la clase entre los tests de un módulo. */
    static boolean existsIn(Module module, String name) {
        Path tests = module.folder().resolve("src/test/java");
        if (!Files.isDirectory(tests)) {
            return false;
        }
        try (Stream<Path> files = Files.walk(tests)) {
            return files.anyMatch(file -> file.endsWith(name + ".java"));
        } catch (IOException error) {
            throw new KitException("No se pudo leer " + tests + ": " + error, error);
        }
    }

    private static JsonNode read(Path file) {
        if (!Files.isRegularFile(file)) {
            return JsonMapper.shared().createObjectNode();
        }
        try {
            return JsonMapper.shared().readTree(Files.readString(file));
        } catch (IOException | JacksonException error) {
            throw new KitException("No se pudo leer " + file + ": " + error.getMessage(), error);
        }
    }
}
