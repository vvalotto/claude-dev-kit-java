package sitio.reservas.web;

import club.reservas.api.ReservasApi.Turno;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.boot.context.properties.ConfigurationProperties;
import sitio.reservas.web.Franja.Estado;

/**
 * Lo que el club ofrece reservar. Se configura en application.properties.
 *
 * @param canchas al menos una
 * @param abre primera hora del día que se puede reservar
 * @param cierra hora en que termina la última reserva, hasta las 23
 */
@ConfigurationProperties("club")
record Oferta(List<String> canchas, int abre, int cierra) {

    private static final int ULTIMA_HORA = 23;

    /**
     * Valida la configuración.
     *
     * @throws IllegalArgumentException si no hay canchas o el horario no es posible
     */
    Oferta {
        if (canchas == null || canchas.isEmpty()) {
            throw new IllegalArgumentException("Falta configurar club.canchas");
        }
        if (abre < 0 || cierra <= abre || cierra > ULTIMA_HORA) {
            throw new IllegalArgumentException(
                    "club.abre y club.cierra no forman un horario: " + abre + " a " + cierra);
        }
        canchas = List.copyOf(canchas);
    }

    /**
     * Dice si el club tiene esa cancha.
     *
     * @param cancha el nombre
     * @return falso si no está configurada
     */
    boolean tiene(String cancha) {
        return canchas.contains(cancha);
    }

    /**
     * Arma las horas de un día.
     *
     * @param dia el día que se muestra
     * @param ocupados los horarios ya reservados, con su reserva
     * @param ahora el momento en que se consulta
     * @return una franja por cada hora en que el club está abierto, con las reservas que la ocupan
     */
    List<Franja> franjas(LocalDate dia, List<Turno> ocupados, LocalDateTime ahora) {
        return IntStream.range(abre, cierra)
                .mapToObj(hora -> franja(dia.atTime(hora, 0), ocupados, ahora))
                .toList();
    }

    private static Franja franja(
            LocalDateTime inicio, List<Turno> ocupados, LocalDateTime ahora) {
        LocalTime desde = inicio.toLocalTime();
        LocalTime hasta = desde.plusHours(1);
        List<Turno> reservas =
                ocupados.stream().filter(turno -> comparten(turno, desde, hasta)).toList();
        Estado estado = Estado.LIBRE;
        if (inicio.isBefore(ahora)) {
            estado = Estado.PASADA;
        } else if (!reservas.isEmpty()) {
            estado = Estado.OCUPADA;
        }
        return new Franja(desde, hasta, estado, reservas);
    }

    private static boolean comparten(Turno turno, LocalTime desde, LocalTime hasta) {
        return turno.desde().isBefore(hasta) && desde.isBefore(turno.hasta());
    }
}
