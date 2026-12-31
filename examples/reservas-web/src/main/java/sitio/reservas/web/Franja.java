package sitio.reservas.web;

import java.time.LocalTime;

/**
 * Una hora del día y si se puede reservar.
 *
 * @param desde hora en que empieza
 * @param hasta hora en que termina
 * @param estado si se puede reservar
 */
record Franja(LocalTime desde, LocalTime hasta, Estado estado) {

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
