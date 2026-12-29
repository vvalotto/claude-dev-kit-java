package io.github.vvalotto.claudedevkit.tracking;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/** Cálculo y formato de tiempos. */
final class Times {

    private static final int SECONDS_PER_MINUTE = 60;
    private static final double CENTS = 100.0;
    private static final DateTimeFormatter READABLE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'");

    private Times() {}

    static long seconds(OffsetDateTime from, OffsetDateTime to) {
        return Duration.between(from, to).toSeconds();
    }

    /** Minutos con dos decimales. */
    static double minutes(long seconds) {
        return Math.round(seconds * CENTS / SECONDS_PER_MINUTE) / CENTS;
    }

    /** Duración legible, sin las unidades en cero: {@code 2h 15m 30s}. */
    static String duration(long seconds) {
        Duration duration = Duration.ofSeconds(seconds);
        StringBuilder text = new StringBuilder();
        append(text, duration.toHours(), "h");
        append(text, duration.toMinutesPart(), "m");
        append(text, duration.toSecondsPart(), "s");
        return text.isEmpty() ? "0s" : text.toString();
    }

    static String readable(OffsetDateTime instant) {
        return instant == null
                ? "-"
                : READABLE.format(instant.withOffsetSameInstant(ZoneOffset.UTC));
    }

    private static void append(StringBuilder text, long amount, String unit) {
        if (amount > 0) {
            text.append(text.isEmpty() ? "" : " ").append(amount).append(unit);
        }
    }
}
