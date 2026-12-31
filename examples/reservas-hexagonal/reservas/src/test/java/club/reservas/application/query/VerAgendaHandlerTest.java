package club.reservas.application.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.application.AgendasEnMemoria;
import club.reservas.application.PedidoRechazado;
import club.reservas.application.query.VerAgendaView.Turno;
import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Casos: docs/plans/US-003-test-design.md, T2. */
class VerAgendaHandlerTest {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);

    private final AgendasEnMemoria agendas = new AgendasEnMemoria();
    private final VerAgendaHandler handler = new VerAgendaHandler(agendas);

    @Test
    void unDiaSinReservasDaUnaListaVacia() {
        assertEquals(List.of(), ocupados());
    }

    @Test
    void ordenaPorHoraDeInicio() {
        guardar("cancha-1", LUNES, 18, 10);

        assertEquals(List.of(turno(10), turno(18)), ocupados());
    }

    @Test
    void soloMuestraElRecursoYElDiaPedidos() {
        guardar("cancha-1", LUNES, 10);
        guardar("cancha-2", LUNES, 12);
        guardar("cancha-1", LUNES.plusDays(1), 14);

        assertEquals(List.of(turno(10)), ocupados());
    }

    @Test
    void rechazaUnRecursoVacio() {
        VerAgenda consulta = new VerAgenda(" ", LUNES);

        var error = assertThrows(PedidoRechazado.class, () -> handler.ejecutar(consulta));

        assertTrue(error.getMessage().contains("recurso"), error.getMessage());
    }

    private List<Turno> ocupados() {
        return handler.ejecutar(new VerAgenda("cancha-1", LUNES)).ocupados();
    }

    private void guardar(String recurso, LocalDate fecha, Integer... horas) {
        List<Reserva> reservas =
                Stream.of(horas)
                        .map(hora -> new Reserva("r-" + hora, horario(hora), "Ana"))
                        .toList();
        agendas.guardar(new Agenda(recurso, fecha, reservas));
    }

    private static Horario horario(int hora) {
        return new Horario(LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0));
    }

    private static Turno turno(int hora) {
        return new Turno(
                LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0), "r-" + hora, "Ana");
    }
}
