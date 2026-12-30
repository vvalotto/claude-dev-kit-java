package club.reservas.application.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.application.AgendasEnMemoria;
import club.reservas.application.PedidoRechazado;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tarea T7. Casos: docs/plans/US-001-test-design.md. */
class CrearReservaHandlerTest {

    private static final LocalDate FECHA = LocalDate.of(2027, 3, 15);
    private static final Clock RELOJ =
            Clock.fixed(Instant.parse("2027-03-10T09:30:00Z"), ZoneOffset.UTC);

    private final AgendasEnMemoria agendas = new AgendasEnMemoria();
    private final CrearReservaHandler handler =
            new CrearReservaHandler(agendas, () -> "r-1", RELOJ);

    @Test
    void guardaLaReservaYDevuelveSuNumero() {
        assertEquals("r-1", handler.ejecutar(pedido("cancha-1", FECHA, "10:00", "11:00", "Ana")));

        Horario horario = new Horario(LocalTime.of(10, 0), LocalTime.of(11, 0));
        assertEquals(
                List.of(new Reserva("r-1", horario, "Ana")),
                agendas.de("cancha-1", FECHA).reservas());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "superpuesta, cancha-1, 2027-03-15, 15:30, 16:30, Bruno, 15:00 a 16:00",
        "pasada, cancha-1, 2027-03-10, 09:00, 10:00, Bruno, ya pasó",
        "horario inválido, cancha-1, 2027-03-15, 12:00, 11:00, Bruno, 12:00 a 11:00",
        "sin nombre, cancha-1, 2027-03-15, 12:00, 13:00, '', nombre",
        "sin recurso, '', 2027-03-15, 12:00, 13:00, Bruno, recurso"
    })
    void rechazaConElMotivoYNoGuarda(
            String caso,
            String recurso,
            LocalDate fecha,
            String desde,
            String hasta,
            String nombre,
            String motivo) {
        handler.ejecutar(pedido("cancha-1", FECHA, "15:00", "16:00", "Ana"));
        List<Reserva> antes = agendas.de("cancha-1", FECHA).reservas();

        CrearReserva pedido = pedido(recurso, fecha, desde, hasta, nombre);
        PedidoRechazado error =
                assertThrows(PedidoRechazado.class, () -> handler.ejecutar(pedido));

        assertTrue(error.getMessage().contains(motivo), error.getMessage());
        assertEquals(antes, agendas.de("cancha-1", FECHA).reservas());
        assertEquals(List.of(), agendas.de("cancha-1", LocalDate.of(2027, 3, 10)).reservas());
    }

    private static CrearReserva pedido(
            String recurso, LocalDate fecha, String desde, String hasta, String nombre) {
        return new CrearReserva(
                recurso, fecha, LocalTime.parse(desde), LocalTime.parse(hasta), nombre);
    }
}
