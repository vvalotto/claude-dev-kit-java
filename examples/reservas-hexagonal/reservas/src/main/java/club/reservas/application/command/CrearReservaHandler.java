package club.reservas.application.command;

import club.reservas.application.PedidoRechazado;
import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import club.reservas.domain.agenda.ReservaRechazada;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.function.Supplier;

/** Caso de uso: reservar un recurso. */
public final class CrearReservaHandler {

    private final Agendas agendas;
    private final Supplier<String> numeros;
    private final Clock reloj;

    /**
     * Crea el handler.
     *
     * @param agendas dónde se guardan las reservas
     * @param numeros da un número distinto cada vez
     * @param reloj la hora del club
     */
    public CrearReservaHandler(Agendas agendas, Supplier<String> numeros, Clock reloj) {
        this.agendas = agendas;
        this.numeros = numeros;
        this.reloj = reloj;
    }

    /**
     * Hace la reserva y la guarda.
     *
     * @param comando los datos del pedido
     * @return el número de la reserva
     * @throws PedidoRechazado si una regla del negocio lo impide; no se guarda nada
     */
    public String ejecutar(CrearReserva comando) {
        try {
            Horario horario = new Horario(comando.desde(), comando.hasta());
            Reserva reserva = new Reserva(numeros.get(), horario, comando.nombre());
            Agenda agenda = agendas.de(comando.recurso(), comando.fecha());
            agenda.reservar(reserva, LocalDateTime.now(reloj));
            agendas.guardar(agenda);
            return reserva.numero();
        } catch (ReservaRechazada rechazo) {
            throw new PedidoRechazado(rechazo.getMessage(), rechazo);
        }
    }
}
