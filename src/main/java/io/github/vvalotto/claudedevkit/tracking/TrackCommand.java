package io.github.vvalotto.claudedevkit.tracking;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.KitException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Comandos que miden el tiempo de una historia. Los usan las fases y los skills de tracking. */
@Command(
        name = "track",
        description = "Mide el tiempo real de una historia, por fase y por tarea.",
        mixinStandardHelpOptions = true)
public final class TrackCommand implements Callable<Integer> {

    private static final String US_HELP = "ID de la historia (por defecto, la que está en curso).";
    private static final int LAST_PHASE = 9;
    private static final int SECONDS_PER_MINUTE = 60;

    @ParentCommand private KitCommand kit;

    @Spec private CommandSpec spec;

    /** Constructor que usa picocli. */
    public TrackCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        return KitCommand.usage(spec);
    }

    @Command(name = "init", description = "Inicia el tracking de una historia.")
    void init(
            @Parameters(paramLabel = "US", description = "ID, por ejemplo US-001.") String id,
            @Parameters(paramLabel = "TITULO", description = "Título.") String title,
            @Parameters(paramLabel = "PUNTOS", description = "Puntos.") int points,
            @Parameters(paramLabel = "PRODUCTO", description = "Producto.") String product,
            @Option(names = "--replace", description = "Descarta el tracking anterior.")
                    boolean replace) {
        TrackingStore store = store();
        if (store.exists(id) && !replace) {
            throw new KitException(
                    "Ya existe tracking para " + id + ". Para empezar de cero: --replace");
        }
        store.save(Tracking.start(Story.of(id, title, points, product), kit.clock()));
        print("✅ Tracking iniciado: %s — %s", id, title);
        print("   Archivo: %s", store.pathOf(id));
    }

    @Command(name = "start-phase", description = "Inicia una fase, o continúa la abierta.")
    void startPhase(
            @Parameters(paramLabel = "N", description = "Número de fase, de 0 a 9.") int number,
            @Parameters(paramLabel = "NOMBRE", description = "Nombre de la fase.") String name,
            @Option(names = "--us-id", paramLabel = "US", description = US_HELP) String id) {
        if (number < 0 || number > LAST_PHASE) {
            throw new KitException("La fase " + number + " no existe: van de 0 a 9.");
        }
        Tracking tracking = find(id);
        tracking.startPhase(number, name);
        store().save(tracking);
        print("▶️  Fase %d iniciada: %s [%s]", number, name, tracking.usId());
    }

    @Command(name = "end-phase", description = "Cierra la fase en curso.")
    void endPhase(
            @Parameters(paramLabel = "N", description = "Número de fase, de 0 a 9.") int number,
            @Option(names = "--approved", description = "La aprobó el usuario.") boolean approved,
            @Option(names = "--us-id", paramLabel = "US", description = US_HELP) String id) {
        Tracking tracking = find(id);
        Phase phase = tracking.endPhase(number, approved);
        store().save(tracking);
        print(
                "✅ Fase %d completada [%s] — %s",
                number, tracking.usId(), Times.duration(tracking.snapshot().ownSeconds(phase)));
    }

    @Command(name = "start-task", description = "Inicia una tarea de la fase en curso.")
    void startTask(
            @Parameters(paramLabel = "TAREA", description = "ID de la tarea.") String task,
            @Parameters(paramLabel = "NOMBRE", description = "Nombre.") String name,
            @Parameters(paramLabel = "TIPO", description = "Dominio, test, etc.") String type,
            @Option(names = "--us-id", paramLabel = "US", description = US_HELP) String id) {
        Tracking tracking = find(id);
        tracking.startTask(task, name, type);
        store().save(tracking);
        print("▶️  Tarea iniciada: %s — %s [%s]", task, name, tracking.usId());
    }

    @Command(name = "end-task", description = "Cierra una tarea de la fase en curso.")
    void endTask(
            @Parameters(paramLabel = "TAREA", description = "ID de la tarea.") String task,
            @Parameters(paramLabel = "ARCHIVO", arity = "0..1", description = "Archivo creado.")
                    String file,
            @Option(names = "--us-id", paramLabel = "US", description = US_HELP) String id) {
        Tracking tracking = find(id);
        tracking.endTask(task, file);
        store().save(tracking);
        print("✅ Tarea completada: %s [%s]", task, tracking.usId());
    }

    @Command(name = "pause", description = "Pausa el tracking.")
    void pause(
            @Parameters(
                            paramLabel = "MOTIVO",
                            arity = "0..1",
                            defaultValue = "",
                            description = "Motivo.")
                    String reason,
            @Option(names = "--us-id", paramLabel = "US", description = US_HELP) String id) {
        Tracking tracking = find(id);
        tracking.pause(reason);
        store().save(tracking);
        print("⏸️  Tracking pausado [%s]. Para reanudar: kit track resume", tracking.usId());
    }

    @Command(name = "resume", description = "Reanuda el tracking pausado.")
    void resume(@Option(names = "--us-id", paramLabel = "US", description = US_HELP) String id) {
        Tracking tracking = find(id);
        Pause pause = tracking.resume();
        store().save(tracking);
        print(
                "▶️  Tracking reanudado [%s] — pausa de %s",
                tracking.usId(), Times.duration(pause.durationSeconds()));
    }

    @Command(name = "status", description = "Muestra la fase en curso y las fases completadas.")
    void status(@Option(names = "--us-id", paramLabel = "US", description = US_HELP) String id) {
        Tracking tracking = find(id);
        TrackingFile file = tracking.snapshot();
        print("📊 Tracking: %s — %s", file.metadata().usId(), file.metadata().usTitle());
        print("   Estado:   %s", state(tracking));
        tracking.currentPhase()
                .ifPresent(
                        phase ->
                                print(
                                        "   Fase:     %d %s",
                                        phase.phaseNumber(), phase.phaseName()));
        tracking.currentTask().ifPresent(task -> print("   Tarea:    %s", task.taskName()));
        print("   Fases completadas: %s", completedPhases(file.phases()));
        print(
                "   Tiempo:   %d min (efectivo: %d min)",
                file.timeline().totalElapsedSeconds() / SECONDS_PER_MINUTE,
                file.timeline().effectiveSeconds() / SECONDS_PER_MINUTE);
        print(
                "   Tareas:   %d de %d completadas",
                file.summary().completedTasks(), file.summary().totalTasks());
    }

    @Command(name = "end", description = "Cierra el tracking de la historia.")
    void end(@Parameters(paramLabel = "US", arity = "0..1", description = US_HELP) String id) {
        Tracking tracking = find(id);
        tracking.end();
        store().save(tracking);
        TrackingFile file = tracking.snapshot();
        print("🏁 Tracking finalizado: %s", tracking.usId());
        print("   Fases completadas: %s", completedPhases(file.phases()));
        print("   Tiempo total: %s", Times.duration(file.timeline().totalElapsedSeconds()));
        String unmeasured =
                file.phases().stream()
                        .filter(phase -> phase.status() != Status.COMPLETED)
                        .map(phase -> String.valueOf(phase.phaseNumber()))
                        .collect(Collectors.joining(" "));
        if (!unmeasured.isEmpty()) {
            print("⚠️  Fases sin cerrar, que quedan sin medir: %s", unmeasured);
        }
    }

    @Command(name = "report", description = "Muestra el reporte de una historia, en Markdown.")
    void report(@Parameters(paramLabel = "US", arity = "0..1", description = US_HELP) String id) {
        print("%s", Reports.full(find(id).snapshot()));
    }

    @Command(name = "history", description = "Muestra las historias medidas, en Markdown.")
    void history(
            @Option(names = "--last", paramLabel = "N", description = "Solo las N más recientes.")
                    Integer last) {
        if (last != null && last < 1) {
            throw new KitException("--last tiene que ser 1 o más.");
        }
        List<Tracking> all = store().all();
        if (all.isEmpty()) {
            throw new KitException("No hay historias medidas.");
        }
        print("%s", Reports.history(all.stream().map(Tracking::snapshot).toList(), last));
    }

    private Tracking find(String id) {
        return Optional.ofNullable(id).map(store()::load).orElseGet(store()::active);
    }

    private TrackingStore store() {
        return new TrackingStore(kit.project(), kit.clock());
    }

    private void print(String format, Object... values) {
        PrintWriter out = spec.commandLine().getOut();
        out.println(String.format(format, values));
    }

    private static String state(Tracking tracking) {
        if (tracking.completed()) {
            return "cerrado";
        }
        return tracking.currentPause().isPresent() ? "en pausa" : "en curso";
    }

    private static String completedPhases(List<Phase> phases) {
        String numbers =
                phases.stream()
                        .filter(phase -> phase.status() == Status.COMPLETED)
                        .map(Phase::phaseNumber)
                        .distinct()
                        .sorted()
                        .map(String::valueOf)
                        .collect(Collectors.joining(" "));
        return numbers.isEmpty() ? "-" : numbers;
    }
}
