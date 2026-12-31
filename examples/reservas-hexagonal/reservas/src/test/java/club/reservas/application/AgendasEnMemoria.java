package club.reservas.application;

import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Codigo;
import club.reservas.domain.agenda.CodigoRepetido;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Doble de {@link Agendas} para los tests de los handlers. */
public final class AgendasEnMemoria implements Agendas {

    private final List<Agenda> agendas = new ArrayList<>();
    private int choques;

    /** Las próximas veces que se guarde, otra persona ya habrá tomado el código. */
    public void chocar(int veces) {
        choques = veces;
    }

    @Override
    public Agenda de(String recurso, LocalDate fecha) {
        return agendas.stream()
                .filter(agenda -> agenda.recurso().equals(recurso) && agenda.fecha().equals(fecha))
                .findFirst()
                .map(agenda -> new Agenda(recurso, fecha, agenda.reservas()))
                .orElseGet(() -> new Agenda(recurso, fecha, List.of()));
    }

    @Override
    public Optional<Agenda> conReserva(String numero) {
        return agendas.stream().filter(agenda -> agenda.reserva(numero).isPresent()).findFirst();
    }

    @Override
    public int ultimoOrden(String prefijo) {
        return agendas.stream()
                .flatMap(agenda -> agenda.reservas().stream())
                .mapToInt(reserva -> Codigo.orden(prefijo, reserva.numero()))
                .max()
                .orElse(0);
    }

    @Override
    public void guardar(Agenda agenda) {
        if (choques > 0) {
            choques--;
            throw new CodigoRepetido(agenda.reservas().getLast().numero());
        }
        agendas.removeIf(
                otra ->
                        otra.recurso().equals(agenda.recurso())
                                && otra.fecha().equals(agenda.fecha()));
        agendas.add(agenda);
    }
}
