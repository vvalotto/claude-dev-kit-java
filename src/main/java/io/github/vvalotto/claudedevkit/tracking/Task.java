package io.github.vvalotto.claudedevkit.tracking;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

/** Tarea del plan, dentro de una fase. */
record Task(
        String taskId,
        String taskName,
        String taskType,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt,
        long elapsedSeconds,
        String fileCreated,
        Status status) {

    static Task start(String id, String name, String type, OffsetDateTime now) {
        return new Task(id, name, type, now, null, 0, null, Status.IN_PROGRESS);
    }

    Task complete(String file, OffsetDateTime now) {
        return new Task(
                taskId,
                taskName,
                taskType,
                startedAt,
                now,
                Times.seconds(startedAt, now),
                file,
                Status.COMPLETED);
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    double actualMinutes() {
        return Times.minutes(elapsedSeconds);
    }
}
