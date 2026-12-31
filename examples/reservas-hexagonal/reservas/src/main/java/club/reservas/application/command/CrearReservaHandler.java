package club.reservas.application.command;

import club.reservas.application.PedidoRechazado;
import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Codigo;
import club.reservas.domain.agenda.CodigoRepetido;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import club.reservas.domain.agenda.ReservaRechazada;
import java.time.Clock;
import java.time.LocalDateTime;

/** Caso de uso: reservar un recurso. */
public final class CrearReservaHandler {

    private static final int INTENTOS = 100;

    private final Agendas agendas;
    private final Clock reloj;

    /**
     * Crea el handler.
     *
     * @param agendas dónde se guardan las reservas
     * @param reloj la hora del club
     */
    public CrearReservaHandler(Agendas agendas, Clock reloj) {
        this.agendas = agendas;
        this.reloj = reloj;
    }

    /**
     * Hace la reserva y la guarda.
     *
     * @param comando los datos del pedido
     * @return el código de la reserva
     * @throws PedidoRechazado si una regla del negocio lo impide, o si otros toman una y otra vez
     *     el código elegido; no se guarda nada
     */
    public String ejecutar(CrearReserva comando) {
        try {
            return reservar(comando, INTENTOS);
        } catch (ReservaRechazada rechazo) {
            throw new PedidoRechazado(rechazo.getMessage(), rechazo);
        }
    }

    /** Si alguien con el mismo nombre guardó antes, el código ya está tomado: prueba con otro. */
    private String reservar(CrearReserva comando, int intentos) {
        try {
            return guardar(comando);
        } catch (CodigoRepetido repetido) {
            if (intentos == 1) {
                throw new PedidoRechazado(
                        "Hay muchas reservas a la vez: volvé a probar", repetido);
            }
            return reservar(comando, intentos - 1);
        }
    }

    private String guardar(CrearReserva comando) {
        Horario horario = new Horario(comando.desde(), comando.hasta());
        String prefijo = Codigo.prefijo(comando.nombre());
        String numero = new Codigo(prefijo, agendas.ultimoOrden(prefijo) + 1).toString();
        Reserva reserva = new Reserva(numero, horario, comando.nombre());
        Agenda agenda = agendas.de(comando.recurso(), comando.fecha());
        agenda.reservar(reserva, LocalDateTime.now(reloj));
        agendas.guardar(agenda);
        return numero;
    }
}
