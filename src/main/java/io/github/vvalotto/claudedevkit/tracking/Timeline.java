package io.github.vvalotto.claudedevkit.tracking;

import java.time.OffsetDateTime;

/** Inicio, fin y totales de tiempo de una historia. */
record Timeline(
        OffsetDateTime startedAt,
        OffsetDateTime completedAt,
        long totalElapsedSeconds,
        long effectiveSeconds,
        long pausedSeconds) {}
