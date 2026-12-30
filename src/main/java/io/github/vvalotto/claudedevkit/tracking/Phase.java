package io.github.vvalotto.claudedevkit.tracking;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/** Una pasada por una fase de {@code /implement-us}. Repetir una fase cerrada crea otra pasada. */
record Phase(
        int phaseNumber,
        String phaseName,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt,
        long elapsedSeconds,
        Status status,
        List<Task> tasks,
        boolean autoApproved,
        long userApprovalTimeSeconds) {

    Phase {
        tasks = tasks == null ? List.of() : List.copyOf(tasks);
    }

    static Phase start(int number, String name, OffsetDateTime now) {
        return new Phase(number, name, now, null, 0, Status.IN_PROGRESS, List.of(), true, 0);
    }

    Phase complete(OffsetDateTime now, boolean approvedByUser) {
        return new Phase(
                phaseNumber,
                phaseName,
                startedAt,
                now,
                Times.seconds(startedAt, now),
                Status.COMPLETED,
                tasks,
                !approvedByUser,
                userApprovalTimeSeconds);
    }

    Phase with(Task task) {
        List<Task> updated = new ArrayList<>(tasks);
        updated.add(task);
        return withTasks(updated);
    }

    Phase replace(Task before, Task after) {
        return withTasks(tasks.stream().map(task -> task == before ? after : task).toList());
    }

    private Phase withTasks(List<Task> updated) {
        return new Phase(
                phaseNumber,
                phaseName,
                startedAt,
                completedAt,
                elapsedSeconds,
                status,
                updated,
                autoApproved,
                userApprovalTimeSeconds);
    }
}
