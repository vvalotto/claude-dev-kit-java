package club.reservas.application.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.application.AgendasEnMemoria;
import club.reservas.application.PedidoRechazado;
import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tarea T9. Casos: docs/plans/US-001-test-design.md. */
class VerReservaHandlerTest {

    private static final LocalDate FECHA = LocalDate.of(2027, 3, 15);

    private final AgendasEnMemoria agendas = new AgendasEnMemoria();
    private final VerReservaHandler handler = new VerReservaHandler(agendas);

    @Test
    void devuelveLosDatosDeEsaReserva() {
        agendas.guardar(
                new Agenda(
                        "cancha-1",
                        FECHA,
                        List.of(reserva("r-1", 10, "Ana"), reserva("r-2", 15, "Bruno"))));

        assertEquals(
                new VerReservaView("r-2", "cancha-1", FECHA, "15:00 a 16:00", "Bruno"),
                handler.ejecutar(new VerReserva("r-2")));
    }

    @Test
    void ignoraMayusculasYEspacios() {
        agendas.guardar(new Agenda("cancha-1", FECHA, List.of(reserva("ANA-1", 10, "Ana"))));

        assertEquals("ANA-1", handler.ejecutar(new VerReserva(" ana-1 ")).numero());
    }

    @Test
    void informaElNumeroQueNoExiste() {
        PedidoRechazado error =
                assertThrows(
                        PedidoRechazado.class, () -> handler.ejecutar(new VerReserva("r-9")));
        assertTrue(error.getMessage().contains("r-9"), error.getMessage());
    }

    private static Reserva reserva(String numero, int hora, String nombre) {
        return new Reserva(
                numero, new Horario(LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0)), nombre);
    }
}
