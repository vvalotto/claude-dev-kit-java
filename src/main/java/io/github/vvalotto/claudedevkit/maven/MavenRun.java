package io.github.vvalotto.claudedevkit.maven;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Ejecución de Maven ya terminada.
 *
 * @param exitCode código de salida
 * @param output todo lo que mostró
 */
public record MavenRun(int exitCode, String output) {

    private static final String COMPILATION = "COMPILATION ERROR";
    private static final String ERROR = "[ERROR] ";

    /** Desde acá Maven repite siempre la misma ayuda. */
    private static final String HELP = "To see the full stack trace";

    private static final int MAX_ERRORS = 15;

    /**
     * Ejecuta Maven y exige que termine bien.
     *
     * @param project proyecto
     * @param arguments fases, objetivos y opciones
     */
    public static void require(MavenProject project, List<String> arguments) {
        MavenRun run = execute(project, arguments);
        if (run.exitCode() != 0) {
            throw new KitException(
                    "Maven falló:\n   " + String.join("\n   ", run.errors(MAX_ERRORS)));
        }
    }

    /**
     * Informa cómo correr solo los tests unitarios de todo el proyecto.
     *
     * @return argumentos de Maven
     */
    public static List<String> unitTests() {
        return Suite.UNIT.arguments("", List.of());
    }

    static MavenRun execute(MavenProject project, List<String> arguments) {
        List<String> command =
                new ArrayList<>(
                        project.executable()
                                .orElseThrow(
                                        () ->
                                                new KitException(
                                                        "No hay Maven: falta mvnw en el proyecto"
                                                                + " y mvn en el sistema.")));
        command.addAll(List.of("--batch-mode", "--no-transfer-progress", "--fail-at-end"));
        command.addAll(arguments);
        try {
            Process process =
                    new ProcessBuilder(command)
                            .directory(project.root().toAbsolutePath().toFile())
                            .redirectErrorStream(true)
                            .start();
            process.getOutputStream().close();
            String output =
                    new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            return new MavenRun(process.waitFor(), output);
        } catch (IOException error) {
            throw new KitException("No se pudo ejecutar Maven: " + error.getMessage(), error);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new KitException("Se interrumpió la ejecución de Maven.", error);
        }
    }

    boolean compiled() {
        return !output.contains(COMPILATION);
    }

    /** Los primeros errores que informó Maven, sin repetir. */
    List<String> errors(int limit) {
        return output.lines()
                .filter(line -> line.startsWith(ERROR))
                .map(line -> line.substring(ERROR.length()).strip())
                .takeWhile(line -> !line.startsWith(HELP))
                .filter(line -> !line.isEmpty() && !line.contains(COMPILATION))
                .filter(line -> !line.startsWith("-> [Help"))
                .distinct()
                .limit(limit)
                .toList();
    }
}
