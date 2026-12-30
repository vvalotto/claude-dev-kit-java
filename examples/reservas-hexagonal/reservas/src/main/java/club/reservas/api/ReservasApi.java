package club.reservas.api;

import club.reservas.application.PedidoRechazado;
import club.reservas.application.command.CrearReserva;
import club.reservas.application.command.CrearReservaHandler;
import club.reservas.application.query.VerReserva;
import club.reservas.application.query.VerReservaHandler;
import club.reservas.application.query.VerReservaView;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Entrada al contexto de reservas: recibe textos y devuelve la respuesta para el usuario. */
public final class ReservasApi {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final CrearReservaHandler crear;
    private final VerReservaHandler ver;

    /**
     * Crea la entrada.
     *
     * @param crear atiende las reservas nuevas
     * @param ver atiende las consultas
     */
    public ReservasApi(CrearReservaHandler crear, VerReservaHandler ver) {
        this.crear = crear;
        this.ver = ver;
    }

    /**
     * Reserva un recurso.
     *
     * @param recurso qué se reserva
     * @param fecha el día, como «2027-03-15»
     * @param desde hora en que empieza, como «10:00»
     * @param hasta hora en que termina
     * @param nombre quién reserva
     * @return la confirmación con el número, o el motivo del rechazo
     */
    public Respuesta reservar(
            String recurso, String fecha, String desde, String hasta, String nombre) {
        try {
            CrearReserva comando =
                    new CrearReserva(recurso, fecha(fecha), hora(desde), hora(hasta), nombre);
            return new Respuesta(true, "Reserva confirmada: " + crear.ejecutar(comando));
        } catch (PedidoRechazado rechazo) {
            return new Respuesta(false, rechazo.getMessage());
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
}
