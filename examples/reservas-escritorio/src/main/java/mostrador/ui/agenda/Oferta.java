package mostrador.ui.agenda;

import club.reservas.api.ReservasApi;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import mostrador.ui.agenda.Franja.Estado;

/**
 * Lo que el club ofrece reservar.
 *
 * @param canchas al menos una
 * @param abre primera hora del día que se puede reservar
 * @param cierra hora en que termina la última reserva, hasta las 23
 */
public record Oferta(List<String> canchas, int abre, int cierra) {

    private static final int ULTIMA_HORA = 23;

    /**
     * Valida la configuración.
     *
     * @throws IllegalArgumentException si no hay canchas o el horario no es posible
     */
    public Oferta {
        if (canchas.isEmpty()) {
            throw new IllegalArgumentException("Falta configurar las canchas");
        }
        if (abre < 0 || cierra <= abre || cierra > ULTIMA_HORA) {
            throw new IllegalArgumentException(
                    "El club no puede abrir a las " + abre + " y cerrar a las " + cierra);
        }
        canchas = List.copyOf(canchas);
    }

    /**
     * Arma las horas de un día.
     *
     * @param dia el que se muestra
     * @param ocupados los horarios ya reservados
     * @param ahora el momento en que se consulta
     * @return una franja por cada hora en que el club está abierto
     */
    List<Franja> franjas(
            LocalDate dia, List<ReservasApi.Turno> ocupados, LocalDateTime ahora) {
        return IntStream.range(abre, cierra)
                .mapToObj(hora -> franja(dia.atTime(hora, 0), ocupados, ahora))
                .toList();
    }

    private static Franja franja(
            LocalDateTime inicio, List<ReservasApi.Turno> ocupados, LocalDateTime ahora) {
        LocalTime desde = inicio.toLocalTime();
        LocalTime hasta = desde.plusHours(1);
        String detalle =
                ocupados.stream()
                        .filter(turno -> turno.desde().isBefore(hasta))
                        .filter(turno -> desde.isBefore(turno.hasta()))
                        .map(turno -> turno.numero() + ", " + turno.nombre())
                        .collect(Collectors.joining("; "));
        Estado estado = detalle.isEmpty() ? Estado.LIBRE : Estado.OCUPADA;
        return new Franja(
                desde, hasta, inicio.isBefore(ahora) ? Estado.PASADA : estado, detalle);
    }
}
