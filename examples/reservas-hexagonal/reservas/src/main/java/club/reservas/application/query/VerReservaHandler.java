package club.reservas.application.query;

import club.reservas.application.PedidoRechazado;
import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Reserva;
import java.util.Optional;

/** Consulta: ver una reserva por su número. */
public final class VerReservaHandler {

    private final Agendas agendas;

    /**
     * Crea el handler.
     *
     * @param agendas dónde se guardan las reservas
     */
    public VerReservaHandler(Agendas agendas) {
        this.agendas = agendas;
    }

    /**
     * Busca la reserva.
     *
     * @param consulta el número buscado
     * @return sus datos
     * @throws PedidoRechazado si no existe
     */
    public VerReservaView ejecutar(VerReserva consulta) {
        String numero = consulta.numero().strip();
        Optional<Agenda> agenda = agendas.conReserva(numero);
        return agenda.flatMap(una -> una.reserva(numero).map(reserva -> vista(una, reserva)))
                .orElseThrow(() -> new PedidoRechazado("No existe la reserva " + numero));
    }

    private static VerReservaView vista(Agenda agenda, Reserva reserva) {
        return new VerReservaView(
                reserva.numero(),
                agenda.recurso(),
                agenda.fecha(),
                reserva.horario().toString(),
                reserva.nombre());
    }
}
