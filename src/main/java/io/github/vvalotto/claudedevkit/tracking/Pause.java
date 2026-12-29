package io.github.vvalotto.claudedevkit.tracking;

import java.time.OffsetDateTime;

/** Interrupción pedida por el usuario. Su tiempo no cuenta como efectivo. */
record Pause(
        String pauseId,
        OffsetDateTime startedAt,
        OffsetDateTime resumedAt,
        long durationSeconds,
        String reason) {

    Pause resume(OffsetDateTime now) {
        return new Pause(pauseId, startedAt, now, Times.seconds(startedAt, now), reason);
    }

    boolean active() {
        return resumedAt == null;
    }

    long secondsUntil(OffsetDateTime now) {
        return active() ? Times.seconds(startedAt, now) : durationSeconds;
    }
}
