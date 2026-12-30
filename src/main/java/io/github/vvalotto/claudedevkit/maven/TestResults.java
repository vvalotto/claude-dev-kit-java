package io.github.vvalotto.claudedevkit.maven;

import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.Xml;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.w3c.dom.Element;

/**
 * Resultados de una ejecución de tests, según los archivos que dejan Surefire y Failsafe.
 *
 * <p>Se cuentan los tests uno por uno: el total que informa Surefire es 0 si la clase tiene tests
 * anidados.
 *
 * @param total tests ejecutados, sin contar los saltados
 * @param skipped tests saltados
 * @param failures tests que fallaron, con su motivo
 */
record TestResults(long total, long skipped, List<String> failures) {

    private static final Path SCENARIOS = Path.of("target", "bdd-results.xml");

    static TestResults read(MavenProject project, Suite suite) {
        return read(files(project, suite));
    }

    static TestResults read(List<Path> files) {
        List<Element> cases = new ArrayList<>();
        for (Path file : files) {
            cases.addAll(Xml.descendants(parse(file), "testcase"));
        }
        long skipped = cases.stream().filter(test -> has(test, "skipped")).count();
        List<String> failures =
                cases.stream()
                        .filter(test -> has(test, "failure") || has(test, "error"))
                        .map(TestResults::describe)
                        .toList();
        return new TestResults(cases.size() - skipped, skipped, failures);
    }

    /** Borra los resultados anteriores para no contarlos como de esta ejecución. */
    static void clear(MavenProject project, Suite suite) {
        try {
            for (Path file : files(project, suite)) {
                Files.delete(file);
            }
            if (suite.runsScenarios()) {
                for (Module module : project.modules()) {
                    Files.deleteIfExists(module.folder().resolve(SCENARIOS));
                }
            }
        } catch (IOException error) {
            throw new KitException("No se pudieron borrar los resultados: " + error, error);
        }
    }

    static List<Path> files(MavenProject project, Suite suite) {
        List<Path> files = new ArrayList<>();
        for (Module module : project.modules()) {
            for (String report : suite.reports()) {
                files.addAll(list(module.folder().resolve("target").resolve(report)));
            }
        }
        return files;
    }

    private static List<Path> list(Path folder) {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.getFileName().toString().matches("TEST-.*\\.xml"))
                    .sorted()
                    .toList();
        } catch (IOException error) {
            throw new KitException("No se pudo leer " + folder + ": " + error, error);
        }
    }

    private static Element parse(Path file) {
        try {
            return Xml.parse(Files.readString(file), file.toString());
        } catch (IOException error) {
            throw new KitException("No se pudo leer " + file + ": " + error, error);
        }
    }

    private static String describe(Element test) {
        Element cause =
                Stream.of("failure", "error")
                        .flatMap(kind -> Xml.children(test, kind).stream())
                        .findFirst()
                        .orElseThrow();
        String type = cause.getAttribute("type").replaceFirst(".*\\.", "");
        String message = cause.getAttribute("message").lines().findFirst().orElse("");
        return "%s.%s — %s%s"
                .formatted(
                        test.getAttribute("classname").replaceFirst(".*\\.", ""),
                        test.getAttribute("name"),
                        type,
                        message.isBlank() ? "" : ": " + message);
    }

    private static boolean has(Element test, String child) {
        return !Xml.children(test, child).isEmpty();
    }
}
