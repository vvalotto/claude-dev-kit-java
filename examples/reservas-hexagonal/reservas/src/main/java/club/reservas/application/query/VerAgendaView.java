package club.reservas.application.query;

import java.time.LocalTime;
import java.util.List;

/**
 * Los horarios ocupados de un recurso en un día.
 *
 * @param ocupados por hora de inicio
 */
public record VerAgendaView(List<Turno> ocupados) {

    /** Guarda una copia de la lista. */
    public VerAgendaView {
        ocupados = List.copyOf(ocupados);
    }

    /**
     * Un horario ocupado y su reserva.
     *
     * @param desde hora en que empieza
     * @param hasta hora en que termina
     * @param numero el de la reserva
     * @param nombre quién reservó
     */
    public record Turno(LocalTime desde, LocalTime hasta, String numero, String nombre) {}
}
