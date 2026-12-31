package club.reservas.api;

import club.reservas.application.PedidoRechazado;
import club.reservas.application.command.CrearReserva;
import club.reservas.application.command.CrearReservaHandler;
import club.reservas.application.query.VerAgenda;
import club.reservas.application.query.VerAgendaHandler;
import club.reservas.application.query.VerAgendaView;
import club.reservas.application.query.VerReserva;
import club.reservas.application.query.VerReservaHandler;
import club.reservas.application.query.VerReservaView;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.stream.Collectors;

/** Entrada al contexto de reservas: recibe textos y devuelve la respuesta para el usuario. */
public final class ReservasApi {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final CrearReservaHandler crear;
    private final VerReservaHandler ver;
    private final VerAgendaHandler verAgenda;

    /**
     * Crea la entrada.
     *
     * @param crear atiende las reservas nuevas
     * @param ver atiende las consultas de una reserva
     * @param verAgenda atiende las consultas de un día
     */
    public ReservasApi(
            CrearReservaHandler crear, VerReservaHandler ver, VerAgendaHandler verAgenda) {
        this.crear = crear;
        this.ver = ver;
        this.verAgenda = verAgenda;
    }

    /**
     * Reserva un recurso.
     *
     * @param recurso qué se reserva
     * @param fecha el día, como «2027-03-15»
     * @param desde hora en que empieza, como «10:00»
     * @param hasta hora en que termina
     * @param nombre quién reserva
     * @return la confirmación y el número, o el motivo del rechazo
     */
    public Alta reservar(
            String recurso, String fecha, String desde, String hasta, String nombre) {
        try {
            CrearReserva comando =
                    new CrearReserva(recurso, fecha(fecha), hora(desde), hora(hasta), nombre);
            String numero = crear.ejecutar(comando);
            return new Alta(new Respuesta(true, "Reserva confirmada: " + numero), numero);
        } catch (PedidoRechazado rechazo) {
            return new Alta(new Respuesta(false, rechazo.getMessage()), "");
        }
    }

    /**
     * Muestra una reserva.
     *
     * @param numero el que se recibió al reservar
     * @return los datos, o el aviso de que no existe
     */
    public Respuesta ver(String numero) {
        try {
            VerReservaView reserva = ver.ejecutar(new VerReserva(numero));
            return new Respuesta(
                    true,
                    "%s, %s, %s, a nombre de %s"
                            .formatted(
                                    reserva.recurso(),
                                    reserva.fecha(),
                                    reserva.horario(),
                                    reserva.nombre()));
        } catch (PedidoRechazado rechazo) {
            return new Respuesta(false, rechazo.getMessage());
        }
    }

    /**
     * Muestra los horarios ocupados de un día.
     *
     * @param recurso qué se quiere reservar
     * @param fecha el día, como «2027-03-15»
     * @return los horarios por hora de inicio, o el motivo del rechazo
     */
    public Dia agenda(String recurso, String fecha) {
        try {
            VerAgendaView vista = verAgenda.ejecutar(new VerAgenda(recurso, fecha(fecha)));
            List<Turno> ocupados =
                    vista.ocupados().stream()
                            .map(ReservasApi::turno)
                            .toList();
            return new Dia(new Respuesta(true, texto(recurso, fecha, ocupados)), ocupados);
        } catch (PedidoRechazado rechazo) {
            return new Dia(new Respuesta(false, rechazo.getMessage()), List.of());
        }
    }

    private static String texto(String recurso, String fecha, List<Turno> ocupados) {
        String horarios =
                ocupados.stream()
                        .map(ReservasApi::texto)
                        .collect(Collectors.joining(", "));
        return "%s, %s, %s"
                .formatted(
                        recurso,
                        fecha,
                        horarios.isEmpty() ? "sin reservas" : "ocupado: " + horarios);
    }

    private static Turno turno(VerAgendaView.Turno turno) {
        return new Turno(turno.desde(), turno.hasta(), turno.numero(), turno.nombre());
    }

    private static String texto(Turno turno) {
        return "%s a %s (%s, %s)"
                .formatted(turno.desde(), turno.hasta(), turno.numero(), turno.nombre());
    }

    private static LocalDate fecha(String texto) {
        try {
            return LocalDate.parse(texto, FECHA);
        } catch (DateTimeParseException error) {
            throw new PedidoRechazado(
                    "La fecha «" + texto + "» no es válida: se escribe como 2027-03-15", error);
        }
    }

    private static LocalTime hora(String texto) {
        try {
            return LocalTime.parse(texto, HORA);
        } catch (DateTimeParseException error) {
            throw new PedidoRechazado(
                    "La hora «" + texto + "» no es válida: se escribe como 10:00", error);
        }
    }

    /**
     * Resultado de un pedido.
     *
     * @param aceptada falso si se rechazó
     * @param texto lo que se le muestra al usuario
     */
    public record Respuesta(boolean aceptada, String texto) {}

    /**
     * Una reserva pedida.
     *
     * @param respuesta el texto para el usuario
     * @param numero el de la reserva; vacío si se rechazó
     */
    public record Alta(Respuesta respuesta, String numero) {}

    /**
     * Los horarios ocupados de un día.
     *
     * @param respuesta el texto para el usuario
     * @param ocupados los mismos horarios, para dibujarlos; vacía si se rechazó
     */
    public record Dia(Respuesta respuesta, List<Turno> ocupados) {

        /** Guarda una copia de la lista. */
        public Dia {
            ocupados = List.copyOf(ocupados);
        }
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
