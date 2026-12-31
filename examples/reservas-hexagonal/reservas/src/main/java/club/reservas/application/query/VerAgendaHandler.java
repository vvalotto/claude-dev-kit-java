package club.reservas.application.query;

import club.reservas.application.PedidoRechazado;
import club.reservas.application.query.VerAgendaView.Turno;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import club.reservas.domain.agenda.ReservaRechazada;
import java.util.Comparator;

/** Consulta: ver los horarios ocupados de un día. */
public final class VerAgendaHandler {

    private final Agendas agendas;

    /**
     * Crea el handler.
     *
     * @param agendas dónde se guardan las reservas
     */
    public VerAgendaHandler(Agendas agendas) {
        this.agendas = agendas;
    }

    /**
     * Busca los horarios ocupados.
     *
     * @param consulta el recurso y el día
     * @return los horarios, por hora de inicio
     * @throws PedidoRechazado si falta el recurso
     */
    public VerAgendaView ejecutar(VerAgenda consulta) {
        try {
            return new VerAgendaView(
                    agendas.de(consulta.recurso(), consulta.fecha()).reservas().stream()
                            .map(Reserva::horario)
                            .sorted(Comparator.comparing(Horario::desde))
                            .map(horario -> new Turno(horario.desde(), horario.hasta()))
                            .toList());
        } catch (ReservaRechazada rechazo) {
            throw new PedidoRechazado(rechazo.getMessage(), rechazo);
        }
    }
}
