package io.github.vvalotto.claudedevkit.tracking;

import io.github.vvalotto.claudedevkit.KitException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Tiempo de una historia: sus fases, tareas y pausas, y las reglas para abrirlas y cerrarlas. */
final class Tracking {

    private final Story story;
    private final Clock clock;
    private final OffsetDateTime startedAt;
    private final List<Phase> phases;
    private final List<Pause> pauses;
    private OffsetDateTime completedAt;

    private Tracking(Clock clock, TrackingFile file) {
        this.clock = clock;
        this.story = file.metadata();
        this.startedAt = file.timeline().startedAt();
        this.completedAt = file.timeline().completedAt();
        this.phases = new ArrayList<>(file.phases());
        this.pauses = new ArrayList<>(file.pauses());
    }

    static Tracking start(Story story, Clock clock) {
        Timeline timeline = new Timeline(now(clock), null, 0, 0, 0);
        return new Tracking(clock, new TrackingFile(story, timeline, List.of(), List.of(), null));
    }

    static Tracking restore(TrackingFile file, Clock clock) {
        return new Tracking(clock, file);
    }

    /**
     * Abre una fase, o continúa la que quedó abierta con ese número. Puede haber otra abierta: es
     * lo que pasa cuando una fase falla y hay que volver a una anterior.
     */
    void startPhase(int number, String name) {
        requireOpen();
        if (openPhase(number).isEmpty()) {
            phases.add(Phase.start(number, name, now()));
        }
    }

    Phase endPhase(int number, boolean approvedByUser) {
        requireOpen();
        Phase phase =
                openPhase(number)
                        .orElseThrow(
                                () -> new KitException("La fase " + number + " no está abierta."));
        Phase completed = phase.complete(now(), approvedByUser);
        replace(phase, completed);
        return completed;
    }

    void startTask(String id, String name, String type) {
        Phase phase = requirePhase();
        if (openTask(phase, id).isPresent()) {
            throw new KitException("La tarea " + id + " ya está abierta.");
        }
        replace(phase, phase.with(Task.start(id, name, type, now())));
    }

    void endTask(String id, String file) {
        Phase phase = requirePhase();
        Task task =
                openTask(phase, id)
                        .orElseThrow(
                                () -> new KitException("La tarea " + id + " no está abierta."));
        replace(phase, phase.replace(task, task.complete(file, now())));
    }

    void pause(String reason) {
        requireOpen();
        if (currentPause().isPresent()) {
            throw new KitException("Ya hay una pausa activa. Para reanudar: kit track resume");
        }
        String id = "pause_%03d".formatted(pauses.size() + 1);
        pauses.add(new Pause(id, now(), null, 0, reason));
    }

    Pause resume() {
        Pause pause =
                currentPause().orElseThrow(() -> new KitException("No hay pausa activa."));
        Pause resumed = pause.resume(now());
        pauses.set(pauses.indexOf(pause), resumed);
        return resumed;
    }

    /** Cierra el tracking. Una pausa olvidada termina en ese momento. */
    void end() {
        requireOpen();
        if (currentPause().isPresent()) {
            resume();
        }
        completedAt = now();
    }

    String usId() {
        return story.usId();
    }

    boolean completed() {
        return completedAt != null;
    }

    Optional<Phase> currentPhase() {
        return last(phases, phase -> phase.status() == Status.IN_PROGRESS);
    }

    Optional<Task> currentTask() {
        return currentPhase()
                .flatMap(phase -> last(phase.tasks(), task -> task.status() == Status.IN_PROGRESS));
    }

    Optional<Pause> currentPause() {
        return last(pauses, Pause::active);
    }

    /** Estado completo, con los totales calculados a este momento. */
    TrackingFile snapshot() {
        OffsetDateTime until = completed() ? completedAt : now();
        long elapsed = Times.seconds(startedAt, until);
        long paused = pauses.stream().mapToLong(pause -> pause.secondsUntil(until)).sum();
        Timeline timeline =
                new Timeline(startedAt, completedAt, elapsed, elapsed - paused, paused);
        return new TrackingFile(
                story, timeline, List.copyOf(phases), List.copyOf(pauses), Summary.of(phases));
    }

    private void replace(Phase before, Phase after) {
        phases.set(phases.indexOf(before), after);
    }

    private Optional<Phase> openPhase(int number) {
        return last(
                phases,
                phase -> phase.phaseNumber() == number && phase.status() == Status.IN_PROGRESS);
    }

    private Phase requirePhase() {
        requireOpen();
        return currentPhase().orElseThrow(() -> new KitException("No hay fase activa."));
    }

    private void requireOpen() {
        if (completed()) {
            throw new KitException("El tracking de " + story.usId() + " ya está cerrado.");
        }
    }

    private OffsetDateTime now() {
        return now(clock);
    }

    /** El formato del kit base guarda microsegundos. */
    private static OffsetDateTime now(Clock clock) {
        return OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
    }

    private static Optional<Task> openTask(Phase phase, String id) {
        return last(
                phase.tasks(),
                task -> task.taskId().equals(id) && task.status() == Status.IN_PROGRESS);
    }

    private static <T> Optional<T> last(List<T> items, Predicate<T> condition) {
        return items.reversed().stream().filter(condition).findFirst();
    }
}
