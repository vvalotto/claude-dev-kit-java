package io.github.vvalotto.claudedevkit.quality;

import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.maven.JavaSource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Informe de CodeGuard. Termina con código 0 aunque haya hallazgos o le falte leer un archivo, así
 * que se decide por su JSON.
 */
final class CodeGuard {

    /** Verificaciones que rechazan ante cualquier hallazgo o si no se ejecutaron. */
    private static final Map<String, Metric> GATES =
            Map.of("security", Metric.CODEGUARD, "complexity", Metric.CC);

    private static final String JAVADOC = "javadoc";
    private static final String JAR = ".claude/lib/codeguard.jar";

    private final JsonNode report;

    private CodeGuard(JsonNode report) {
        this.report = report;
    }

    static CodeGuard run(Path project, List<JavaSource> sources) {
        Path jar = project.resolve(JAR).toAbsolutePath();
        if (!Files.isRegularFile(jar)) {
            throw new KitException("Falta CodeGuard: no existe " + JAR + ".");
        }
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.addAll(List.of("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8"));
        command.addAll(List.of("-jar", jar.toString()));
        command.addAll(List.of("--format", "json", "--analysis-type", "full"));
        command.addAll(List.of("--config", Thresholds.FILE));
        sources.stream().map(JavaSource::path).forEach(command::add);
        try {
            Path errors = Files.createTempFile("codeguard", ".txt");
            try {
                return execute(project, command, errors);
            } finally {
                Files.delete(errors);
            }
        } catch (IOException error) {
            throw new KitException("No se pudo ejecutar CodeGuard: " + error, error);
        }
    }

    private static CodeGuard execute(Path project, List<String> command, Path errors)
            throws IOException {
        Process process =
                new ProcessBuilder(command)
                        .directory(project.toFile())
                        .redirectError(errors.toFile())
                        .start();
        String output =
                new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        try {
            int code = process.waitFor();
            if (code != 0) {
                throw new KitException(
                        "CodeGuard terminó con código " + code + ": " + summary(errors));
            }
            return new CodeGuard(JsonMapper.shared().readTree(output));
        } catch (JacksonException error) {
            throw new KitException("CodeGuard no devolvió un JSON válido.", error);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new KitException("Se interrumpió CodeGuard.", error);
        }
    }

    /** La primera línea propia: Java antepone avisos si hay opciones en el entorno. */
    private static String summary(Path errors) throws IOException {
        try (Stream<String> lines = Files.lines(errors)) {
            return lines.filter(line -> !line.startsWith("Picked up"))
                    .findFirst()
                    .orElse("sin mensaje");
        }
    }

    /**
     * Clasifica los hallazgos.
     *
     * @param expected cantidad de archivos que tenía que analizar
     * @param findings dónde anotarlos
     */
    void check(int expected, Findings findings) {
        checkComplete(expected, findings);
        for (JsonNode skipped : report.path("summary").path("checks_skipped")) {
            Metric gate = GATES.get(skipped.asString());
            if (gate != null) {
                findings.fail(gate, "CodeGuard no ejecutó «" + skipped.asString() + "»");
            }
        }
        report.path("results").forEach(result -> classify(result, findings));
    }

    /** Un análisis a medias no demuestra nada. */
    void checkComplete(int expected, Findings findings) {
        JsonNode summary = report.path("summary");
        int analyzed = summary.path("total_files").asInt(0);
        if (!summary.path("complete").asBoolean(false)) {
            findings.fail(Metric.CODEGUARD, "el análisis de CodeGuard quedó incompleto");
        }
        if (analyzed != expected) {
            findings.fail(
                    Metric.CODEGUARD,
                    "CodeGuard analizó %d de %d archivos: revisá exclude_patterns en %s"
                            .formatted(analyzed, expected, Thresholds.FILE));
        }
        int known = summary.path("known_issues").asInt(0);
        if (known > 0) {
            findings.warn(known + " hallazgo(s) omitidos por la línea de base de CodeGuard");
        }
    }

    /** Elementos públicos sin Javadoc. Avisa si el proyecto desactivó esa verificación. */
    void checkJavadoc(Findings findings) {
        for (JsonNode skipped : report.path("summary").path("checks_skipped")) {
            if (JAVADOC.equals(skipped.asString())) {
                findings.warn("CodeGuard no revisó el Javadoc: está desactivado");
            }
        }
        for (JsonNode result : report.path("results")) {
            if (JAVADOC.equals(result.path("check").asString(""))) {
                findings.fail(Metric.CODEGUARD, describe(result));
            }
        }
    }

    /** Totales por gravedad, para el informe. */
    Map<String, Integer> totals() {
        JsonNode summary = report.path("summary");
        Map<String, Integer> totals = new LinkedHashMap<>();
        totals.put("errors", summary.path("errors").asInt(0));
        totals.put("warnings", summary.path("warnings").asInt(0));
        totals.put("info", summary.path("infos").asInt(0));
        return totals;
    }

    private static String describe(JsonNode result) {
        return "%s %s:%d — %s"
                .formatted(
                        result.path("check").asString(""),
                        result.path("file").asString("?"),
                        result.path("line").asInt(0),
                        result.path("message").asString(""));
    }

    private static void classify(JsonNode result, Findings findings) {
        String check = result.path("check").asString("");
        String text = describe(result);
        boolean error = "error".equalsIgnoreCase(result.path("severity").asString(""));
        if (error || GATES.containsKey(check)) {
            findings.fail(GATES.getOrDefault(check, Metric.CODEGUARD), text);
        } else {
            findings.warn(text);
        }
    }
}
