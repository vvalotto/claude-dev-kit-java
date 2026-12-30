package io.github.vvalotto.claudedevkit.maven;

import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;

/**
 * Cantidad de tests de la última ejecución completa. Los escenarios de Cucumber no se cuentan.
 *
 * @param unit tests unitarios
 * @param integration tests de integración
 */
public record TestCounts(long unit, long integration) {

    private static final String SCENARIOS = "BddTest.xml";

    /**
     * Borra los resultados anteriores para no contarlos.
     *
     * @param project proyecto
     */
    public static void clear(MavenProject project) {
        TestResults.clear(project, Suite.ALL);
    }

    /**
     * Cuenta los tests que dejaron su resultado.
     *
     * @param project proyecto
     * @return las cantidades
     */
    public static TestCounts read(MavenProject project) {
        List<Path> unit =
                TestResults.files(project, Suite.UNIT).stream()
                        .filter(Predicate.not(file -> file.toString().endsWith(SCENARIOS)))
                        .toList();
        return new TestCounts(
                TestResults.read(unit).total(),
                TestResults.read(project, Suite.INTEGRATION).total());
    }
}
