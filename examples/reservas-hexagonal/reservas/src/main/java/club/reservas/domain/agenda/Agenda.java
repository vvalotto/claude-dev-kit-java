package club.reservas.domain.agenda;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Las reservas de un recurso en un día. Cuida que no se superpongan. */
public final class Agenda {

    private final String recurso;
    private final LocalDate fecha;
    private final List<Reserva> reservas;
    private final List<Reserva> nuevas = new ArrayList<>();

    /**
     * Crea la agenda con las reservas que ya tiene.
     *
     * @param recurso qué se reserva
     * @param fecha el día
     * @param reservas las ya aceptadas
     * @throws ReservaRechazada si el recurso está vacío
     */
    public Agenda(String recurso, LocalDate fecha, List<Reserva> reservas) {
        if (recurso.isBlank()) {
            throw new ReservaRechazada("Falta el recurso que se reserva");
        }
        this.recurso = recurso;
        this.fecha = fecha;
        this.reservas = new ArrayList<>(reservas);
    }

    /**
     * Suma una reserva.
     *
     * @param reserva la que se pide
     * @param ahora el momento en que se pide
     * @throws ReservaRechazada si ya empezó o se superpone con otra; la agenda no cambia
     */
    public void reservar(Reserva reserva, LocalDateTime ahora) {
        Horario pedido = reserva.horario();
        if (fecha.atTime(pedido.desde()).isBefore(ahora)) {
            throw new ReservaRechazada("El horario " + pedido + " del " + fecha + " ya pasó");
        }
        for (Reserva otra : reservas) {
            if (otra.horario().seSuperponeCon(pedido)) {
                throw new ReservaRechazada(
                        recurso + " ya está reservado el " + fecha + " de " + otra.horario());
            }
        }
        reservas.add(reserva);
        nuevas.add(reserva);
    }

    /**
     * Busca una reserva de esta agenda.
     *
     * @param numero el de la reserva, sin distinguir mayúsculas
     * @return la reserva, o vacío si no es de esta agenda
     */
    public Optional<Reserva> reserva(String numero) {
        return reservas.stream().filter(reserva -> reserva.tieneNumero(numero)).findFirst();
    }

    /**
     * Lista las reservas.
     *
     * @return una copia, en el orden en que se hicieron
     */
    public List<Reserva> reservas() {
        return List.copyOf(reservas);
    }

    /**
     * Lista las que se sumaron con {@link #reservar}: las que falta guardar.
     *
     * @return una copia, en el orden en que se hicieron
     */
    public List<Reserva> nuevas() {
        return List.copyOf(nuevas);
    }

    /** Qué se reserva. */
    public String recurso() {
        return recurso;
    }

    /** El día de las reservas. */
    public LocalDate fecha() {
        return fecha;
    }
}
