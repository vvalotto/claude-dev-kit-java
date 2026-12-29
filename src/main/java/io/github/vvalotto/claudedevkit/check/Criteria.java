package io.github.vvalotto.claudedevkit.check;

import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Criterios de aceptación de una historia: AC1, AC2… */
final class Criteria {

    private Criteria() {}

    /** Los que faltan entre AC1 y el último esperado. */
    static Set<Integer> missing(int expected, Collection<Integer> covered) {
        return IntStream.rangeClosed(1, expected)
                .filter(number -> !covered.contains(number))
                .boxed()
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /** Los que la historia no tiene. */
    static Set<Integer> unknown(int expected, Collection<Integer> covered) {
        return covered.stream()
                .filter(number -> number < 1 || number > expected)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    static String names(Collection<Integer> numbers) {
        return numbers.stream().map(number -> "AC" + number).collect(Collectors.joining(", "));
    }
}
