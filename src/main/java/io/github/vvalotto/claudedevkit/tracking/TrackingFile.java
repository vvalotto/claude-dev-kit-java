package io.github.vvalotto.claudedevkit.tracking;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Contenido de un archivo de tracking. Es el mismo formato que usa claude-dev-kit. */
record TrackingFile(
        Story metadata,
        Timeline timeline,
        List<Phase> phases,
        List<Pause> pauses,
        Summary summary) {

    TrackingFile {
        phases = phases == null ? List.of() : List.copyOf(phases);
        pauses = pauses == null ? List.of() : List.copyOf(pauses);
    }

    /**
     * Segundos propios de una fase cerrada. Si hubo que volver a fases anteriores sin cerrarla,
     * ese tiempo es de ellas. Las pausas no cuentan.
     */
    long ownSeconds(Phase phase) {
        List<Interval> others = new ArrayList<>();
        phases.subList(phases.indexOf(phase) + 1, phases.size())
                .forEach(later -> others.add(new Interval(later.startedAt(), later.completedAt())));
        pauses.forEach(pause -> others.add(new Interval(pause.startedAt(), pause.resumedAt())));
        others.sort(Comparator.comparing(Interval::from));

        Duration own = Duration.ZERO;
        OffsetDateTime counted = phase.startedAt();
        for (Interval other : others) {
            OffsetDateTime from = earliest(other.from(), phase.completedAt());
            if (from.isAfter(counted)) {
                own = own.plus(Duration.between(counted, from));
            }
            counted = latest(counted, earliest(other.to(), phase.completedAt()));
        }
        return own.plus(Duration.between(counted, phase.completedAt())).toSeconds();
    }

    /** Un final nulo es algo que sigue abierto. */
    private static OffsetDateTime earliest(OffsetDateTime instant, OffsetDateTime limit) {
        return instant == null || instant.isAfter(limit) ? limit : instant;
    }

    private static OffsetDateTime latest(OffsetDateTime one, OffsetDateTime other) {
        return one.isAfter(other) ? one : other;
    }

    private record Interval(OffsetDateTime from, OffsetDateTime to) {}
}
