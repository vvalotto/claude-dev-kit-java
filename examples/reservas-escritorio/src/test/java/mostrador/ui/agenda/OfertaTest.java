package mostrador.ui.agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.api.ReservasApi.Turno;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tarea T3. Casos: docs/plans/US-001-test-design.md. */
class OfertaTest {

    private static final LocalDate DIA = LocalDate.of(2027, 3, 15);
    private static final Oferta OFERTA = new Oferta(List.of("cancha-1"), 8, 12);

    @Test
    void distingueLibreOcupadaYPasada() {
        List<String> textos =
                textos(
                        List.of(
                                turno("08:00", "09:00", "ANA-1", "Ana"),
                                turno("10:30", "11:15", "BETO-1", "Beto"),
                                turno("11:15", "11:45", "CAMI-1", "Cami")),
                        "09:01");
        assertEquals(
                List.of(
                        "08:00 a 09:00 · Ya pasó · ANA-1, Ana",
                        "09:00 a 10:00 · Ya pasó",
                        "10:00 a 11:00 · Ocupado · BETO-1, Beto",
                        "11:00 a 12:00 · Ocupado · BETO-1, Beto; CAMI-1, Cami"),
                textos);
    }

    @Test
    void enElLimiteTodaviaSePuedeReservar() {
        assertEquals("09:00 a 10:00 · Libre", textos(List.of(), "09:00").get(1));
        List<Turno> pegado = List.of(turno("09:00", "10:00", "ANA-1", "Ana"));
        assertEquals("08:00 a 09:00 · Libre", textos(pegado, "08:00").get(0));
        assertEquals("10:00 a 11:00 · Libre", textos(pegado, "08:00").get(2));
    }

    @ParameterizedTest
    @CsvSource({"-1, 10", "10, 10", "11, 10", "8, 24"})
    void rechazaUnHorarioImposible(int abre, int cierra) {
        List<String> canchas = List.of("cancha-1");
        IllegalArgumentException error =
                assertThrows(
                        IllegalArgumentException.class, () -> new Oferta(canchas, abre, cierra));
        assertTrue(error.getMessage().contains(String.valueOf(cierra)), error.getMessage());
    }

    @Test
    void aceptaElHorarioMasAmplioPeroNoUnClubSinCanchas() {
        assertEquals(23, new Oferta(List.of("cancha-1"), 0, 23).cierra());
        List<String> ninguna = List.of();
        assertThrows(IllegalArgumentException.class, () -> new Oferta(ninguna, 8, 22));
    }

    private static List<String> textos(List<Turno> ocupados, String ahora) {
        return OFERTA.franjas(DIA, ocupados, DIA.atTime(LocalTime.parse(ahora))).stream()
                .map(Franja::texto)
                .toList();
    }

    private static Turno turno(String desde, String hasta, String numero, String nombre) {
        return new Turno(LocalTime.parse(desde), LocalTime.parse(hasta), numero, nombre);
    }
}
