package club.reservas.domain.agenda;

import java.time.LocalDate;
import java.util.Optional;

/** Las agendas que el club ya tiene. */
public interface Agendas {

    /**
     * Busca la agenda de un recurso en un día.
     *
     * @param recurso qué se reserva
     * @param fecha el día
     * @return la agenda, vacía si todavía no tiene reservas
     */
    Agenda de(String recurso, LocalDate fecha);

    /**
     * Busca la agenda que contiene una reserva.
     *
     * @param numero el de la reserva
     * @return la agenda, o vacío si ninguna la tiene
     */
    Optional<Agenda> conReserva(String numero);

    /**
     * Guarda las reservas nuevas de una agenda. Las que ya estaban guardadas no cambian.
     *
     * @param agenda la que tiene las reservas nuevas
     * @throws ReservaRechazada si otro programa guardó antes una reserva que se superpone
     */
    void guardar(Agenda agenda);
}
