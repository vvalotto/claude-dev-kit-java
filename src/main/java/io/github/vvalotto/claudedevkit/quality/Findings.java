package io.github.vvalotto.claudedevkit.quality;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Lo que encontró el control: por métrica lo que rechaza, y aparte lo que solo avisa. */
final class Findings {

    private final Map<Metric, List<String>> failures = new EnumMap<>(Metric.class);
    private final List<String> warnings = new ArrayList<>();

    void fail(Metric metric, String message) {
        failures.computeIfAbsent(metric, key -> new ArrayList<>()).add(message);
    }

    void warn(String message) {
        warnings.add(message);
    }

    Map<Metric, List<String>> failures() {
        return failures;
    }

    List<String> warnings() {
        return List.copyOf(warnings);
    }
}
