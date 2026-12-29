package io.github.vvalotto.claudedevkit.check;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Contenido de un {@code .feature}.
 *
 * <p>Las palabras clave van en inglés y el texto en español. Mezclarlas es peligroso: con cabecera
 * en inglés y pasos en español, Cucumber informa el escenario como aprobado sin ejecutar nada.
 */
final class Feature {

    private static final Pattern LANGUAGE =
            Pattern.compile("#\\s*language\\s*:.*", Pattern.CASE_INSENSITIVE);
    private static final Pattern SPANISH =
            Pattern.compile(
                    "(Dado|Dada|Dados|Dadas|Cuando|Entonces|Escenario|Ejemplo|Caracter[ií]stica"
                            + "|Funcionalidad|Antecedentes|Esquema del escenario|Regla|Y|E|Pero)"
                            + "(?=[\\s:]).*");
    private static final Pattern SYNONYM =
            Pattern.compile("(Example|Scenario Template|Rule|Business Need|Ability):.*");
    private static final Pattern SCENARIO = Pattern.compile("Scenario(?: Outline)?:\\s*(.*)");
    private static final Pattern STEP = Pattern.compile("(Given|When|Then|And|But|\\*)\\s.*");
    private static final Pattern TITLE = Pattern.compile("Feature:\\s*(.*)");
    private static final Pattern DOC_STRING = Pattern.compile("(\"\"\"|```).*");

    private final List<String> problems = new ArrayList<>();
    private final List<Scenario> scenarios = new ArrayList<>();
    private String title;
    private boolean inBackground;
    private boolean givenInBackground;
    private String docString;

    private Feature() {}

    static Feature parse(String text) {
        Feature feature = new Feature();
        List<String> lines = text.lines().toList();
        for (int index = 0; index < lines.size(); index++) {
            feature.read(lines.get(index).strip(), index + 1);
        }
        return feature;
    }

    Optional<String> title() {
        return Optional.ofNullable(title);
    }

    List<Scenario> scenarios() {
        return List.copyOf(scenarios);
    }

    Set<Integer> criteria() {
        return scenarios.stream()
                .flatMap(scenario -> scenario.criterion().stream())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /**
     * Busca problemas de formato y de cobertura.
     *
     * @param expected cantidad de criterios de la historia, o vacío si no se conoce
     * @param manual criterios que se verifican a mano y no necesitan escenario
     */
    List<String> problems(Optional<Integer> expected, Set<Integer> manual) {
        List<String> all = new ArrayList<>(problems);
        if (title == null) {
            all.add("falta la línea «Feature:»");
        }
        if (scenarios.isEmpty()) {
            all.add("no hay ningún «Scenario:»");
        }
        scenarios.forEach(scenario -> checkScenario(scenario, all));
        checkCriteria(expected, manual, all);
        return all;
    }

    private void checkScenario(Scenario scenario, List<String> all) {
        if (scenario.criterion().isEmpty()) {
            all.add(scenario.label() + ": el nombre debe ser «ACn — comportamiento»");
        }
        Set<Scenario.Step> missing = scenario.missingSteps(givenInBackground);
        if (!missing.isEmpty()) {
            all.add(
                    missing.stream()
                            .map(Scenario.Step::keyword)
                            .collect(Collectors.joining(", ", scenario.label() + ": falta ", "")));
        }
    }

    private void checkCriteria(
            Optional<Integer> expected, Set<Integer> manual, List<String> all) {
        Set<Integer> covered = criteria();
        int last = expected.orElseGet(() -> covered.stream().max(Integer::compare).orElse(0));
        Set<Integer> missing = Criteria.missing(last, covered);
        missing.removeAll(manual);
        if (!missing.isEmpty()) {
            all.add("criterios sin escenario: " + Criteria.names(missing));
        }
        Set<Integer> unknown = Criteria.unknown(last, covered);
        if (!unknown.isEmpty()) {
            all.add(
                    "escenarios para criterios inexistentes (la historia tiene %d): %s"
                            .formatted(last, Criteria.names(unknown)));
        }
    }

    private void read(String line, int number) {
        if (insideDocString(line) || line.isEmpty()) {
            return;
        }
        if (LANGUAGE.matcher(line).matches()) {
            problem(number, "no usar «# language:»; las palabras clave van en inglés");
        } else if (SPANISH.matcher(line).matches()) {
            problem(number, "palabra clave en español («" + firstWord(line)
                    + "»); usar Feature, Scenario, Given, When, Then o And");
        } else if (SYNONYM.matcher(line).matches()) {
            problem(number, "usar Feature y Scenario en lugar de «" + firstWord(line) + "»");
        } else {
            readKeyword(line, number);
        }
    }

    private void readKeyword(String line, int number) {
        Matcher scenario = SCENARIO.matcher(line);
        Matcher step = STEP.matcher(line);
        Matcher feature = TITLE.matcher(line);
        if (feature.matches()) {
            title = feature.group(1).strip();
        } else if (line.startsWith("Background:")) {
            inBackground = true;
        } else if (scenario.matches()) {
            inBackground = false;
            scenarios.add(new Scenario(scenario.group(1).strip(), number));
        } else if (step.matches()) {
            readStep(step.group(1), number);
        }
    }

    private void readStep(String keyword, int number) {
        Optional<Scenario.Step> step =
                List.of(Scenario.Step.values()).stream()
                        .filter(candidate -> candidate.keyword().equals(keyword))
                        .findFirst();
        if (inBackground) {
            givenInBackground |= step.filter(Scenario.Step.GIVEN::equals).isPresent();
        } else if (scenarios.isEmpty()) {
            problem(number, "paso fuera de un Scenario");
        } else if (step.isPresent()) {
            scenarios.getLast().add(step.get());
        } else if (!scenarios.getLast().hasSteps()) {
            problem(number, "«" + keyword + "» sin un Given, When o Then previo");
        }
    }

    /** El texto entre comillas triples es un dato del paso, no Gherkin. */
    private boolean insideDocString(String line) {
        if (docString != null) {
            if (line.startsWith(docString)) {
                docString = null;
            }
            return true;
        }
        Matcher start = DOC_STRING.matcher(line);
        if (start.matches()) {
            docString = start.group(1);
            return true;
        }
        return false;
    }

    private void problem(int number, String message) {
        problems.add("línea " + number + ": " + message);
    }

    private static String firstWord(String line) {
        return line.split("[\\s:]", 2)[0];
    }
}
