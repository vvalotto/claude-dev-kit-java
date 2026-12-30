package io.github.vvalotto.claudedevkit.quality;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.StoryId;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** Resultado del control. Tiene los campos del informe de claude-dev-kit. */
@JsonPropertyOrder({
    "us_id",
    "fecha",
    "herramienta",
    "archivos",
    "metricas",
    "tests",
    "umbrales",
    "hallazgos",
    "advertencias",
    "excepciones",
    "estado",
    "observaciones"
})
record QualityReport(
        @JsonProperty("us_id") String story,
        @JsonProperty("fecha") String date,
        @JsonProperty("herramienta") String tool,
        @JsonProperty("archivos") List<String> files,
        @JsonProperty("metricas") Metrics metrics,
        @JsonProperty("tests") Tests tests,
        @JsonProperty("umbrales") Limits thresholds,
        @JsonProperty("hallazgos") Map<Metric, List<String>> failures,
        @JsonProperty("advertencias") List<String> warnings,
        @JsonProperty("excepciones") List<String> exceptions,
        @JsonProperty("estado") String state,
        @JsonProperty("observaciones") String notes) {

    static final String APPROVED = "APROBADO";
    static final String REJECTED = "RECHAZADO";

    static String pathOf(String story) {
        return "quality/reports/" + StoryId.require(story) + "-quality.json";
    }

    static QualityReport read(Path project, String story) {
        Path file = project.resolve(pathOf(story));
        if (!Files.isRegularFile(file)) {
            throw new KitException("No existe " + pathOf(story) + ": falta la Fase 7.");
        }
        try {
            return JsonMapper.shared().readValue(Files.readString(file), QualityReport.class);
        } catch (IOException | JacksonException error) {
            throw new KitException("No se pudo leer " + file + ": " + error.getMessage(), error);
        }
    }

    void write(Path project) {
        Path file = project.resolve(pathOf(story));
        try {
            Files.createDirectories(file.getParent());
            String json =
                    JsonMapper.builder()
                            .enable(SerializationFeature.INDENT_OUTPUT)
                            .build()
                            .writeValueAsString(this);
            Files.writeString(file, json + "\n");
        } catch (IOException error) {
            throw new KitException("No se pudo guardar " + file + ": " + error, error);
        }
    }

    /** Tests que corrieron, sin contar los escenarios de Cucumber. */
    record Tests(
            @JsonProperty("unitarios") long unit,
            @JsonProperty("integracion") long integration) {}

    /** Umbrales con los que se decidió. */
    record Limits(
            @JsonProperty("cc_max") int maxComplexity,
            @JsonProperty("coverage_min") double minCoverage) {}

    /** Valores medidos. La cobertura es nula si no hay código que ejecutar. */
    @JsonInclude(JsonInclude.Include.ALWAYS)
    record Metrics(
            @JsonProperty("codeguard") Map<String, Integer> codeGuard,
            @JsonProperty("cc_max") int maxComplexity,
            @JsonProperty("cc_promedio") double averageComplexity,
            @JsonProperty("coverage") Double coverage) {}
}
