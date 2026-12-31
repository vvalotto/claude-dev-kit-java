package club.reservas.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.api.ReservasApi.Alta;
import club.reservas.api.ReservasApi.Dia;
import club.reservas.api.ReservasApi.Respuesta;
import club.reservas.api.ReservasApi.Turno;
import club.reservas.application.command.CrearReservaHandler;
import club.reservas.application.query.VerAgendaHandler;
import club.reservas.application.query.VerReservaHandler;
import club.reservas.infrastructure.persistence.AgendasEnArchivo;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** La api con los handlers y el repositorio reales. Casos: docs/plans/US-001-test-design.md. */
class ReservasApiIT {

    private static final Clock RELOJ =
            Clock.fixed(Instant.parse("2027-03-10T09:30:00Z"), ZoneOffset.UTC);

    @TempDir private Path carpeta;
    private ReservasApi api;

    @BeforeEach
    void conectar() {
        AgendasEnArchivo agendas = new AgendasEnArchivo(carpeta.resolve("reservas.txt"));
        api =
                new ReservasApi(
                        new CrearReservaHandler(agendas, RELOJ),
                        new VerReservaHandler(agendas),
                        new VerAgendaHandler(agendas));
    }

    @Test
    void confirmaYDespuesMuestraLaReserva() {
        assertEquals(
                new Alta(new Respuesta(true, "Reserva confirmada: ANA-1"), "ANA-1"),
                pedir("10:00", "11:00"));
        assertEquals(
                new Respuesta(true, "cancha-1, 2027-03-15, 10:00 a 11:00, a nombre de Ana"),
                api.ver(" ana-1 "));
    }

    @Test
    void traduceElRechazoDelNegocio() {
        reservar("10:00", "11:00");
        Respuesta respuesta = reservar("10:30", "11:30");
        assertFalse(respuesta.aceptada());
        assertTrue(respuesta.texto().contains("10:00 a 11:00"), respuesta.texto());
    }

    @Test
    void informaElNumeroQueNoExiste() {
        assertEquals(new Respuesta(false, "No existe la reserva r-9"), api.ver("r-9"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "otro formato de fecha, 15/03/2027, 10:00, 11:00, 15/03/2027",
        "día que no existe, 2027-02-30, 10:00, 11:00, 2027-02-30",
        "hora sin minutos, 2027-03-15, 10, 11:00, 10",
        "hora con segundos, 2027-03-15, 10:00:30, 11:00, 10:00:30",
        "hora fuera de rango, 2027-03-15, 10:00, 24:00, 24:00"
    })
    void nombraElDatoMalEscrito(
            String caso, String fecha, String desde, String hasta, String dato) {
        Respuesta respuesta =
                api.reservar("cancha-1", fecha, desde, hasta, "Ana").respuesta();
        assertFalse(respuesta.aceptada());
        assertTrue(respuesta.texto().contains("«" + dato + "»"), respuesta.texto());
    }

    @Test
    void muestraLosHorariosOcupados() {
        reservar("18:00", "19:30");
        reservar("10:00", "11:00");

        Dia dia = api.agenda("cancha-1", "2027-03-15");

        assertEquals(
                new Respuesta(
                        true,
                        "cancha-1, 2027-03-15, ocupado: "
                                + "10:00 a 11:00 (ANA-2, Ana), 18:00 a 19:30 (ANA-1, Ana)"),
                dia.respuesta());
        assertEquals(
                List.of(turno("10:00", "11:00", "ANA-2"), turno("18:00", "19:30", "ANA-1")),
                dia.ocupados());
    }

    @Test
    void avisaQueNoHayReservasEseDia() {
        Respuesta esperada = new Respuesta(true, "cancha-1, 2027-03-15, sin reservas");
        assertEquals(new Dia(esperada, List.of()), api.agenda("cancha-1", "2027-03-15"));
    }

    @Test
    void rechazaVerUnDiaConDatosInvalidos() {
        Dia sinRecurso = api.agenda("", "2027-03-15");
        Dia malEscrita = api.agenda("cancha-1", "15/03/2027");

        assertFalse(sinRecurso.respuesta().aceptada());
        assertTrue(sinRecurso.respuesta().texto().contains("recurso"));
        assertFalse(malEscrita.respuesta().aceptada());
        assertTrue(malEscrita.respuesta().texto().contains("«15/03/2027»"));
    }

    private static Turno turno(String desde, String hasta, String numero) {
        return new Turno(LocalTime.parse(desde), LocalTime.parse(hasta), numero, "Ana");
    }

    private Respuesta reservar(String desde, String hasta) {
        return pedir(desde, hasta).respuesta();
    }

    private Alta pedir(String desde, String hasta) {
        return api.reservar("cancha-1", "2027-03-15", desde, hasta, "Ana");
    }
}
