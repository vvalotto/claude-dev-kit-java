package club.reservas.domain.agenda;

import java.time.LocalTime;

/**
 * Horario de una reserva, dentro de un mismo día.
 *
 * @param desde hora en que empieza
 * @param hasta hora en que termina, posterior a la de inicio
 */
public record Horario(LocalTime desde, LocalTime hasta) {

    /**
     * Valida que termine después de empezar.
     *
     * @throws ReservaRechazada si no es así
     */
    public Horario {
        if (!hasta.isAfter(desde)) {
            throw new ReservaRechazada(
                    "El horario " + texto(desde, hasta) + " no termina después de empezar");
        }
    }

    /**
     * Dice si los dos horarios comparten algún momento.
     *
     * @param otro el horario a comparar
     * @return falso también cuando uno termina justo al empezar el otro
     */
    public boolean seSuperponeCon(Horario otro) {
        return desde.isBefore(otro.hasta) && otro.desde.isBefore(hasta);
    }

    @Override
    public String toString() {
        return texto(desde, hasta);
    }

    private static String texto(LocalTime desde, LocalTime hasta) {
        return desde + " a " + hasta;
    }
}
