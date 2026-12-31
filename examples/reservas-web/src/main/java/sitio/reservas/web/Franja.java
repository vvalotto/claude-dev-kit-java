package sitio.reservas.web;

import club.reservas.api.ReservasApi.Turno;
import java.time.LocalTime;
import java.util.List;

/**
 * Una hora del día, si se puede reservar y quién la reservó.
 *
 * @param desde hora en que empieza
 * @param hasta hora en que termina
 * @param estado si se puede reservar
 * @param reservas las que ocupan algún momento de esa hora; vacía si no hay ninguna
 */
record Franja(LocalTime desde, LocalTime hasta, Estado estado, List<Turno> reservas) {

    /** Guarda una copia de las reservas. */
    Franja {
        reservas = List.copyOf(reservas);
    }

    /** Dice si se puede reservar. */
    public boolean libre() {
        return estado == Estado.LIBRE;
    }

    /** Situación de una hora, con el texto que se muestra. */
    enum Estado {
        LIBRE("Libre"),
        OCUPADA("Ocupado"),
        PASADA("Ya pasó");

        private final String texto;

        Estado(String texto) {
            this.texto = texto;
        }

        /** Lo que se muestra. */
        public String texto() {
            return texto;
        }
    }
}
