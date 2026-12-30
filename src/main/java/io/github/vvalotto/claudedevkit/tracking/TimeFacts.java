package io.github.vvalotto.claudedevkit.tracking;

import java.nio.file.Path;
import java.time.Clock;
import java.util.Map;
import java.util.stream.Collectors;

/** Tiempos de una historia para el reporte final. */
public final class TimeFacts {

    private static final String NOTE =
            "El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte."
                    + " El tiempo final está en `/track-report`.";
    private static final String TABLE = "| Fase | Nombre | Duración |\n| --- | --- | --- |\n";

    private TimeFacts() {}

    /**
     * Lee los tiempos medidos hasta ahora.
     *
     * @param project raíz del proyecto
     * @param story historia
     * @param clock reloj
     * @return texto de cada variable de la plantilla
     */
    public static Map<String, String> read(Path project, String story, Clock clock) {
        TrackingStore store = new TrackingStore(project, clock);
        if (!store.exists(story)) {
            return Map.of("ACTIVE_TIME", "no disponible", "TIMES", "No hay tracking.");
        }
        TrackingFile file = store.load(story).snapshot();
        String phases =
                file.phases().stream()
                        .map(phase -> row(file, phase))
                        .collect(Collectors.joining("\n"));
        return Map.of(
                "ACTIVE_TIME", Times.duration(file.timeline().effectiveSeconds()),
                "TIMES", TABLE + phases + "\n\n" + NOTE);
    }

    private static String row(TrackingFile file, Phase phase) {
        return "| %d | %s | %s |"
                .formatted(
                        phase.phaseNumber(),
                        phase.phaseName().replace("|", "\\|"),
                        phase.completedAt() == null
                                ? "en curso"
                                : Times.duration(file.ownSeconds(phase)));
    }
}
