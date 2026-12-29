package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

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

    static BddResults parse(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var builder = factory.newDocumentBuilder();
            builder.setErrorHandler(null);
            NodeList cases =
                    builder.parse(new InputSource(new StringReader(xml)))
                            .getElementsByTagName("testcase");
            return new BddResults(
                    IntStream.range(0, cases.getLength())
                            .mapToObj(index -> run((Element) cases.item(index)))
                            .toList());
        } catch (SAXException | IOException | ParserConfigurationException error) {
            throw new KitException(
                    "Los resultados no son un XML válido: " + error.getMessage(), error);
        }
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
        return test.getElementsByTagName(child).getLength() > 0;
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
