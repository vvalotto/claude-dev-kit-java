package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.Xml;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Resultados que escribe Cucumber en formato JUnit.
 *
 * <p>Se lee ese archivo y no el de Surefire, que pierde el nombre de los {@code Scenario Outline}.
 */
final class BddResults {

    /** Cómo terminó un escenario. */
    enum Outcome {
        /** Ejecutó sus pasos y pasó. */
        PASSED,
        /** Falló, o tiene un paso sin implementar. */
        FAILED,
        /** No se ejecutó. */
        SKIPPED,
        /** Figura como aprobado, pero no ejecutó ningún paso. */
        EMPTY
    }

    /**
     * Una ejecución de un escenario.
     *
     * @param feature título del {@code .feature}
     * @param name nombre del escenario, con el número de ejemplo si es un {@code Scenario Outline}
     * @param outcome cómo terminó
     */
    record Run(String feature, String name, Outcome outcome) {

        boolean of(String title, Scenario scenario) {
            return feature.equals(title)
                    && (name.equals(scenario.name()) || name.startsWith(scenario.name() + " - "));
        }
    }

    private final List<Run> runs;

    private BddResults(List<Run> runs) {
        this.runs = runs;
    }

    static BddResults parse(String xml, String source) {
        return new BddResults(
                Xml.descendants(Xml.parse(xml, source), "testcase").stream()
                        .map(BddResults::run)
                        .toList());
    }

    List<Run> of(String title, Scenario scenario) {
        return runs.stream().filter(run -> run.of(title, scenario)).toList();
    }

    private static Run run(Element test) {
        return new Run(test.getAttribute("classname"), test.getAttribute("name"), outcome(test));
    }

    private static Outcome outcome(Element test) {
        if (has(test, "failure") || has(test, "error")) {
            return Outcome.FAILED;
        }
        if (has(test, "skipped")) {
            return Outcome.SKIPPED;
        }
        return has(test, "system-out") ? Outcome.PASSED : Outcome.EMPTY;
    }

    private static boolean has(Element test, String child) {
        return !Xml.descendants(test, child).isEmpty();
    }

    /** Compara los escenarios declarados con los ejecutados. */
    List<String> problems(Feature feature) {
        List<String> problems = new ArrayList<>();
        String title = feature.title().orElse("");
        for (Scenario scenario : feature.scenarios()) {
            List<Run> executed = of(title, scenario);
            if (executed.isEmpty()) {
                problems.add(scenario.label() + ": no se ejecutó");
            }
            for (Run run : executed) {
                switch (run.outcome()) {
                    case FAILED -> problems.add("escenario fallido: " + run.name());
                    case SKIPPED -> problems.add("escenario saltado: " + run.name());
                    case EMPTY ->
                            problems.add("pasó sin ejecutar ningún paso: " + run.name());
                    case PASSED -> { }
                }
            }
        }
        return problems;
    }
}
