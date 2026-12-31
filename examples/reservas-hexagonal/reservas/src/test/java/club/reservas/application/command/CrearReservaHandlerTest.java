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
import org.junit.jupiter.params.provider.ValueSource;

/** Casos: docs/plans/US-001-test-design.md, T7, y US-004-test-design.md, T3. */
class CrearReservaHandlerTest {

    private static final LocalDate FECHA = LocalDate.of(2027, 3, 15);
    private static final LocalDate OTRO_DIA = FECHA.plusDays(1);
    private static final Clock RELOJ =
            Clock.fixed(Instant.parse("2027-03-10T09:30:00Z"), ZoneOffset.UTC);

    private final AgendasEnMemoria agendas = new AgendasEnMemoria();
    private final CrearReservaHandler handler = new CrearReservaHandler(agendas, RELOJ);

    @Test
    void guardaLaReservaYDevuelveSuNumero() {
        assertEquals(
                "ANA-1",
                handler.ejecutar(pedido("cancha-1", FECHA, "10:00", "11:00", "Ana")));

        Horario horario = new Horario(LocalTime.of(10, 0), LocalTime.of(11, 0));
        assertEquals(
                List.of(new Reserva("ANA-1", horario, "Ana")),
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

    @Test
    void sumaUnoPorCadaReservaConEseNombre() {
        handler.ejecutar(pedido("cancha-1", FECHA, "10:00", "11:00", "Ana"));

        assertEquals(
                "ANA-2",
                handler.ejecutar(pedido("cancha-2", OTRO_DIA, "10:00", "11:00", "Ana Paz")));
        assertEquals(
                "EVA-1",
                handler.ejecutar(pedido("cancha-1", FECHA, "12:00", "13:00", "Eva")));
    }

    @Test
    void unaReservaRechazadaNoGastaNumero() {
        handler.ejecutar(pedido("cancha-1", FECHA, "10:00", "11:00", "Ana"));
        CrearReserva superpuesta = pedido("cancha-1", FECHA, "10:30", "11:30", "Ana");
        assertThrows(PedidoRechazado.class, () -> handler.ejecutar(superpuesta));

        assertEquals(
                "ANA-2",
                handler.ejecutar(pedido("cancha-1", FECHA, "11:00", "12:00", "Ana")));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 99})
    void siOtroTomaElCodigoPruebaDeNuevo(int veces) {
        agendas.chocar(veces);

        assertEquals(
                "ANA-1",
                handler.ejecutar(pedido("cancha-1", FECHA, "10:00", "11:00", "Ana")));
    }

    @Test
    void despuesDeCienIntentosAvisa() {
        agendas.chocar(100);
        CrearReserva pedido = pedido("cancha-1", FECHA, "10:00", "11:00", "Ana");

        PedidoRechazado error =
                assertThrows(PedidoRechazado.class, () -> handler.ejecutar(pedido));

        assertTrue(error.getMessage().contains("volvé a probar"), error.getMessage());
        assertEquals(List.of(), agendas.de("cancha-1", FECHA).reservas());
    }

    private static CrearReserva pedido(
            String recurso, LocalDate fecha, String desde, String hasta, String nombre) {
        return new CrearReserva(
                recurso, fecha, LocalTime.parse(desde), LocalTime.parse(hasta), nombre);
    }
}
