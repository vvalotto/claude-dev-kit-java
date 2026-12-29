package io.github.vvalotto.claudedevkit.check;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Escenario de un {@code .feature}. */
final class Scenario {

    /** Tipos de paso que tiene que tener un escenario. */
    enum Step {
        /** Estado inicial. */
        GIVEN("Given"),
        /** Acción. */
        WHEN("When"),
        /** Resultado observable. */
        THEN("Then");

        private final String keyword;

        Step(String keyword) {
            this.keyword = keyword;
        }

        String keyword() {
            return keyword;
        }
    }

    private static final Pattern CRITERION = Pattern.compile("AC(\\d+)\\s+[—–-]\\s+\\S.*");

    private final String name;
    private final int line;
    private final Set<Step> steps = EnumSet.noneOf(Step.class);
    private Step last;

    Scenario(String name, int line) {
        this.name = name;
        this.line = line;
    }

    String name() {
        return name;
    }

    String label() {
        return "escenario «" + name + "» (línea " + line + ")";
    }

    /** Criterio que verifica, según su nombre: {@code ACn — comportamiento}. */
    Optional<Integer> criterion() {
        Matcher matcher = CRITERION.matcher(name);
        return matcher.matches()
                ? Optional.of(Integer.valueOf(matcher.group(1)))
                : Optional.empty();
    }

    void add(Step step) {
        steps.add(step);
        last = step;
    }

    boolean hasSteps() {
        return last != null;
    }

    Set<Step> missingSteps(boolean givenInBackground) {
        Set<Step> missing = EnumSet.allOf(Step.class);
        missing.removeAll(steps);
        if (givenInBackground) {
            missing.remove(Step.GIVEN);
        }
        return missing;
    }
}
