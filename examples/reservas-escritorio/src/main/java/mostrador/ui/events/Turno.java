package mostrador.ui.events;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Un horario de una cancha en un día.
 *
 * @param cancha cuál
 * @param dia el día
 * @param desde hora en que empieza
 * @param hasta hora en que termina
 */
public record Turno(String cancha, LocalDate dia, LocalTime desde, LocalTime hasta) {

    /** No hay ningún horario elegido. */
    public static final Turno NINGUNO =
            new Turno("", LocalDate.EPOCH, LocalTime.MIDNIGHT, LocalTime.MIDNIGHT);
}
