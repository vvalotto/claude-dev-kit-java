package io.github.vvalotto.claudedevkit.tracking;

import java.util.List;

/** Totales de fases y tareas de una historia. */
record Summary(
        long totalTasks, long completedTasks, long totalPhases, double actualTotalMinutes) {

    static Summary of(List<Phase> phases) {
        List<Task> tasks = phases.stream().flatMap(phase -> phase.tasks().stream()).toList();
        List<Task> completed =
                tasks.stream().filter(task -> task.status() == Status.COMPLETED).toList();
        long seconds = completed.stream().mapToLong(Task::elapsedSeconds).sum();
        return new Summary(tasks.size(), completed.size(), phases.size(), Times.minutes(seconds));
    }
}
