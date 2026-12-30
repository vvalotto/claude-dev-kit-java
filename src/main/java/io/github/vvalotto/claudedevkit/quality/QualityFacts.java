package io.github.vvalotto.claudedevkit.quality;

import io.github.vvalotto.claudedevkit.KitException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Datos del control de calidad para el reporte final. */
public final class QualityFacts {

    private static final String TABLE = "| Métrica | Valor | Umbral |\n| --- | --- | --- |";

    private QualityFacts() {}

    /**
     * Lee el informe de la Fase 7, que tiene que estar aprobado.
     *
     * @param project raíz del proyecto
     * @param story historia
     * @param scenarios escenarios que pasaron
     * @return texto de cada variable de la plantilla
     */
    public static Map<String, String> read(Path project, String story, int scenarios) {
        QualityReport report = QualityReport.read(project, story);
        if (!QualityReport.APPROVED.equals(report.state())) {
            throw new KitException("La calidad no está aprobada: repetí la Fase 7.");
        }
        return Map.of("QUALITY", quality(report), "TESTS", tests(report.tests(), scenarios));
    }

    private static String quality(QualityReport report) {
        QualityReport.Metrics metrics = report.metrics();
        QualityReport.Limits limits = report.thresholds();
        List<String> lines = new ArrayList<>();
        lines.add("**Estado:** " + report.state() + " con CodeGuard\n");
        lines.add(TABLE);
        lines.add(
                "| Complejidad ciclomática (máxima por método) | %d | ≤ %d |"
                        .formatted(metrics.maxComplexity(), limits.maxComplexity()));
        lines.add(
                "| Cobertura (líneas y ramas) | %s | ≥ %s%% |"
                        .formatted(
                                metrics.coverage() == null
                                        ? "no aplica"
                                        : metrics.coverage() + "%",
                                limits.minCoverage()));
        lines.add(
                "\nCodeGuard: %d error(es) y %d advertencia(s)."
                        .formatted(
                                metrics.codeGuard().getOrDefault("errors", 0),
                                metrics.codeGuard().getOrDefault("warnings", 0)));
        if (!report.exceptions().isEmpty()) {
            lines.add("\n**Excepciones aceptadas por el usuario:**\n");
            report.exceptions().forEach(exception -> lines.add("- " + exception));
        }
        return String.join("\n", lines);
    }

    private static String tests(QualityReport.Tests tests, int scenarios) {
        return """
                | Tipo | Cantidad |
                | --- | --- |
                | Unitarios | %d |
                | Integración | %d |
                | Escenarios BDD | %d |"""
                .formatted(tests.unit(), tests.integration(), scenarios);
    }
}
