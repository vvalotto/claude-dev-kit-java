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
     * @param numero el de la reserva, sin distinguir mayúsculas
     * @return la agenda, o vacío si ninguna la tiene
     */
    Optional<Agenda> conReserva(String numero);

    /**
     * Busca el último código usado con un prefijo.
     *
     * @param prefijo el de {@link Codigo}
     * @return el mayor orden entre todas las agendas, o 0 si ninguna reserva lo usa
     */
    int ultimoOrden(String prefijo);

    /**
     * Guarda las reservas nuevas de una agenda, {@link Agenda#nuevas}. Las demás no cambian.
     *
     * @param agenda la que tiene las reservas nuevas
     * @throws ReservaRechazada si otro programa guardó antes una reserva que se superpone
     * @throws CodigoRepetido si otra reserva ya tiene el número de una nueva; no se guarda nada
     */
    void guardar(Agenda agenda);
}
