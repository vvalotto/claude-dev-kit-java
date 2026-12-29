package io.github.vvalotto.claudedevkit.maven;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Grupo de tests. Se distinguen por el nombre de la clase: {@code *Test} es unitario, {@code *IT}
 * es de integración y {@code *BddTest} ejecuta los escenarios de Cucumber.
 */
enum Suite {
    /** Tests unitarios. */
    UNIT("test", "*Test,!*BddTest", null),
    /** Tests de integración. El primer patrón no coincide con nada: omite los unitarios. */
    INTEGRATION("verify", "NingunTestUnitario", "*IT"),
    /** Escenarios de Cucumber. */
    BDD("test", "*BddTest", null),
    /** Todos. */
    ALL("verify", null, null);

    private final String goal;
    private final String surefire;
    private final String failsafe;

    Suite(String goal, String surefire, String failsafe) {
        this.goal = goal;
        this.surefire = surefire;
        this.failsafe = failsafe;
    }

    /**
     * Argumentos de Maven.
     *
     * @param module carpeta del módulo, o vacía para todo el proyecto
     * @param classes clases a ejecutar, o vacía para todas las del grupo
     */
    List<String> arguments(String module, List<String> classes) {
        List<String> arguments = new ArrayList<>(List.of(goal));
        if (!module.isEmpty()) {
            arguments.addAll(List.of("--projects", module, "--also-make"));
        }
        String chosen = String.join(",", classes);
        boolean integration = failsafe != null;
        select(arguments, "test", integration || classes.isEmpty() ? surefire : chosen);
        select(arguments, "it.test", integration && !classes.isEmpty() ? chosen : failsafe);
        return arguments;
    }

    /** Carpetas de {@code target} donde quedan los resultados. */
    List<String> reports() {
        return switch (this) {
            case UNIT, BDD -> List.of("surefire-reports");
            case INTEGRATION -> List.of("failsafe-reports");
            case ALL -> List.of("surefire-reports", "failsafe-reports");
        };
    }

    /** Los resultados de los escenarios los escribe Cucumber, aparte de los de Surefire. */
    boolean runsScenarios() {
        return this == BDD || this == ALL;
    }

    /** Nombre que se escribe en la línea de comandos. */
    @Override
    public String toString() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Sin la segunda opción, Maven falla en el primer módulo que no tiene esos tests. */
    private static void select(List<String> arguments, String property, String pattern) {
        if (pattern != null) {
            String plugin = "test".equals(property) ? "surefire" : "failsafe";
            Stream.of("-D" + property + "=" + pattern,
                            "-D" + plugin + ".failIfNoSpecifiedTests=false")
                    .forEach(arguments::add);
        }
    }
}
