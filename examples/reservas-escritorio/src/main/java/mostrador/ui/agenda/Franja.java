package mostrador.ui.agenda;

import java.time.LocalTime;

/**
 * Una hora del día y si se puede reservar.
 *
 * @param desde hora en que empieza
 * @param hasta hora en que termina
 * @param estado si se puede reservar
 * @param detalle código y nombre de quien reservó; vacío si no hay reserva
 */
public record Franja(LocalTime desde, LocalTime hasta, Estado estado, String detalle) {

    /** Dice si se puede reservar. */
    public boolean libre() {
        return estado == Estado.LIBRE;
    }

    /** Lo que se muestra, como «10:00 a 11:00 · Ocupado · ANA-1, Ana Paz». */
    public String texto() {
        String horario = desde + " a " + hasta + " · " + estado.texto;
        return detalle.isEmpty() ? horario : horario + " · " + detalle;
    }

    /** Situación de una hora. */
    public enum Estado {
        /** Se puede reservar. */
        LIBRE("Libre"),
        /** Hay una reserva en algún momento de esa hora. */
        OCUPADA("Ocupado"),
        /** Ya empezó. */
        PASADA("Ya pasó");

        private final String texto;

        Estado(String texto) {
            this.texto = texto;
        }
    }
}
