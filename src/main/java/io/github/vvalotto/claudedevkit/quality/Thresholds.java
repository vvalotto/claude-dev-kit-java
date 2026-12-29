package io.github.vvalotto.claudedevkit.quality;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.toml.TomlMapper;

/**
 * Umbrales del proyecto.
 *
 * @param maxComplexity complejidad máxima por método
 * @param minCoverage porcentaje mínimo de cobertura
 */
record Thresholds(int maxComplexity, double minCoverage) {

    static final String FILE = "softwarelimpio.toml";

    private static final String SECTION = "claude-dev-kit";
    private static final int CODEGUARD_DEFAULT = 10;
    private static final int MAX_PERCENT = 100;

    static Thresholds read(Path project) {
        Path file = project.resolve(FILE);
        if (!Files.isRegularFile(file)) {
            throw new KitException("No existe " + FILE + " en la raíz del proyecto.");
        }
        JsonNode config = parse(file);
        JsonNode coverage = config.path(SECTION).path("min_coverage");
        if (!coverage.isNumber()
                || coverage.asDouble() < 0
                || coverage.asDouble() > MAX_PERCENT) {
            throw new KitException(
                    "Falta en %s la cobertura mínima, de 0 a 100: [%s] min_coverage = 90"
                            .formatted(FILE, SECTION));
        }
        JsonNode complexity = config.path("codeguard").path("max_cyclomatic_complexity");
        return new Thresholds(
                complexity.isInt() ? complexity.asInt() : CODEGUARD_DEFAULT, coverage.asDouble());
    }

    private static JsonNode parse(Path file) {
        try {
            return new TomlMapper().readTree(Files.readString(file));
        } catch (JacksonException error) {
            throw new KitException(FILE + " no es válido: " + error.getOriginalMessage(), error);
        } catch (IOException error) {
            throw new KitException("No se pudo leer " + FILE + ": " + error, error);
        }
    }
}
