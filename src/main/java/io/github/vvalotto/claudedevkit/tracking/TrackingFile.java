package io.github.vvalotto.claudedevkit.tracking;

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
}
