package io.github.vvalotto.claudedevkit.tracking;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Reportes de tracking en Markdown. */
final class Reports {

    private static final int MAX_TITLE = 40;
    private static final double MINUTES_PER_HOUR = 60.0;
    private static final double SECONDS_PER_MINUTE = 60.0;
    private static final String METRICS_HEADER = "| Métrica | Valor |\n| --- | --- |\n";

    private Reports() {}

    static String full(TrackingFile file) {
        Story story = file.metadata();
        StringBuilder text = new StringBuilder();
        line(text, "# 📈 Reporte de tracking: %s\n", story.usId());
        line(text, "- **Historia:** %s", story.usTitle());
        line(text, "- **Producto:** %s", story.producto());
        line(text, "- **Puntos:** %d", story.usPoints());
        line(text, "- **Estado:** %s", state(file.timeline()));
        times(text, file.timeline());
        phases(text, file);
        if (!file.pauses().isEmpty()) {
            pauses(text, file.pauses());
        }
        metrics(text, file);
        return text.toString();
    }

    /** Historias de la más reciente a la más antigua. Sin límite si {@code last} es nulo. */
    static String history(List<TrackingFile> files, Integer last) {
        List<TrackingFile> recent =
                files.stream()
                        .sorted(
                                Comparator.comparing(
                                                (TrackingFile file) ->
                                                        file.timeline().startedAt().toInstant())
                                        .reversed())
                        .limit(last == null ? files.size() : last)
                        .toList();
        StringBuilder text = new StringBuilder("# 📚 Historial de tracking\n\n");
        text.append("| US | Título | Puntos | Fecha | Tiempo efectivo | Estado |\n");
        text.append("| --- | --- | --- | --- | --- | --- |\n");
        for (TrackingFile file : recent) {
            line(
                    text,
                    "| %s | %s | %d | %s | %s | %s |",
                    file.metadata().usId(),
                    cell(shorten(file.metadata().usTitle())),
                    file.metadata().usPoints(),
                    file.timeline().startedAt().toLocalDate(),
                    Times.duration(file.timeline().effectiveSeconds()),
                    state(file.timeline()));
        }
        statistics(text, recent);
        return text.toString();
    }

    private static void times(StringBuilder text, Timeline timeline) {
        text.append("\n## ⏱️ Tiempo\n\n").append(METRICS_HEADER);
        line(text, "| Inicio | %s |", Times.readable(timeline.startedAt()));
        line(text, "| Fin | %s |", Times.readable(timeline.completedAt()));
        line(text, "| Total | %s |", Times.duration(timeline.totalElapsedSeconds()));
        line(text, "| Efectivo | %s |", Times.duration(timeline.effectiveSeconds()));
        line(text, "| Pausado | %s |", Times.duration(timeline.pausedSeconds()));
    }

    private static void phases(StringBuilder text, TrackingFile file) {
        text.append("\n## 📊 Fases\n\n");
        text.append("| Fase | Nombre | Duración | Tareas | Estado |\n");
        text.append("| --- | --- | --- | --- | --- |\n");
        for (Phase phase : file.phases()) {
            line(
                    text,
                    "| %d | %s | %s | %d | %s |",
                    phase.phaseNumber(),
                    cell(phase.phaseName()),
                    phase.completedAt() == null ? "-" : Times.duration(file.ownSeconds(phase)),
                    phase.tasks().size(),
                    phase.status().label());
        }
    }

    private static void pauses(StringBuilder text, List<Pause> pauses) {
        text.append("\n## ⏸️ Pausas\n\n");
        text.append("| ID | Inicio | Fin | Duración | Motivo |\n");
        text.append("| --- | --- | --- | --- | --- |\n");
        for (Pause pause : pauses) {
            line(
                    text,
                    "| %s | %s | %s | %s | %s |",
                    pause.pauseId(),
                    Times.readable(pause.startedAt()),
                    Times.readable(pause.resumedAt()),
                    pause.active() ? "-" : Times.duration(pause.durationSeconds()),
                    cell(orDash(pause.reason())));
        }
    }

    private static void metrics(StringBuilder text, TrackingFile file) {
        double minutes = file.summary().actualTotalMinutes();
        int points = file.metadata().usPoints();
        text.append("\n## 📐 Métricas\n\n").append(METRICS_HEADER);
        line(
                text,
                "| Tiempo en tareas | %.1f min (%.1f h) |",
                minutes,
                minutes / MINUTES_PER_HOUR);
        if (points > 0) {
            line(text, "| Por punto | %.1f min |", minutes / points);
        }
        line(
                text,
                "| Tareas completadas | %d de %d |",
                file.summary().completedTasks(),
                file.summary().totalTasks());
    }

    private static void statistics(StringBuilder text, List<TrackingFile> files) {
        long seconds = files.stream().mapToLong(file -> file.timeline().effectiveSeconds()).sum();
        int points = files.stream().mapToInt(file -> file.metadata().usPoints()).sum();
        text.append("\n## 📊 Totales\n\n").append(METRICS_HEADER);
        line(text, "| Historias | %d |", files.size());
        line(text, "| Puntos | %d |", points);
        line(text, "| Tiempo efectivo | %s |", Times.duration(seconds));
        if (points > 0) {
            line(text, "| Promedio por punto | %.1f min |", seconds / SECONDS_PER_MINUTE / points);
        }
    }

    private static String state(Timeline timeline) {
        return timeline.completedAt() == null ? "▶️ En curso" : "✅ Completada";
    }

    private static String shorten(String title) {
        return title.length() > MAX_TITLE ? title.substring(0, MAX_TITLE) + "..." : title;
    }

    private static String orDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    /** Un {@code |} en un título partiría la fila de la tabla. */
    private static String cell(String value) {
        return value.replace("|", "\\|");
    }

    private static void line(StringBuilder text, String format, Object... values) {
        text.append(String.format(Locale.ROOT, format, values)).append('\n');
    }
}
