package sitio.reservas.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.api.ReservasApi.Turno;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import sitio.reservas.web.Franja.Estado;

class OfertaTest {

    private static final LocalDate DIA = LocalDate.of(2027, 3, 15);
    private static final LocalDateTime LA_VISPERA = DIA.minusDays(1).atTime(12, 0);

    private final Oferta oferta = new Oferta(List.of("cancha-1", "cancha-2"), 8, 11);

    @ParameterizedTest
    @NullAndEmptySource
    void rechazaUnClubSinCanchas(List<String> canchas) {
        var error =
                assertThrows(IllegalArgumentException.class, () -> new Oferta(canchas, 8, 11));

        assertTrue(error.getMessage().contains("club.canchas"));
    }

    @ParameterizedTest
    @CsvSource({"-1, 10", "10, 10", "11, 10", "8, 24"})
    void rechazaUnHorarioImposible(int abre, int cierra) {
        List<String> canchas = List.of("cancha-1");

        assertThrows(IllegalArgumentException.class, () -> new Oferta(canchas, abre, cierra));
    }

    @Test
    void aceptaElHorarioMasLargo() {
        Oferta todoElDia = new Oferta(List.of("cancha-1"), 0, 23);

        List<Franja> franjas = todoElDia.franjas(DIA, List.of(), LA_VISPERA);

        assertEquals(23, franjas.size());
        assertEquals(LocalTime.of(23, 0), franjas.getLast().hasta());
    }

    @Test
    void conoceSusCanchas() {
        assertTrue(oferta.tiene("cancha-2"));
        assertFalse(oferta.tiene("cancha-9"));
    }

    @Test
    void ofreceUnaFranjaPorHora() {
        assertEquals(
                List.of(
                        franja(8, Estado.LIBRE),
                        franja(9, Estado.LIBRE),
                        franja(10, Estado.LIBRE)),
                oferta.franjas(DIA, List.of(), LA_VISPERA));
    }

    @ParameterizedTest
    @CsvSource({
        "09:00, 10:00, LIBRE OCUPADA LIBRE",
        "09:30, 10:15, LIBRE OCUPADA OCUPADA",
        "07:00, 08:00, LIBRE LIBRE LIBRE",
        "11:00, 12:00, LIBRE LIBRE LIBRE",
        "07:00, 12:00, OCUPADA OCUPADA OCUPADA",
        "09:20, 09:40, LIBRE OCUPADA LIBRE",
    })
    void marcaLasHorasQueTocaUnTurno(LocalTime desde, LocalTime hasta, String esperado) {
        assertEquals(
                esperado,
                estados(oferta.franjas(DIA, List.of(turno(desde, hasta)), LA_VISPERA)));
    }

    @ParameterizedTest
    @CsvSource({
        "2027-03-15T08:59, PASADA LIBRE LIBRE",
        "2027-03-15T09:00, PASADA LIBRE LIBRE",
        "2027-03-15T09:01, PASADA PASADA LIBRE",
        "2027-03-16T00:00, PASADA PASADA PASADA",
    })
    void marcaLasHorasQueYaEmpezaron(LocalDateTime ahora, String esperado) {
        assertEquals(esperado, estados(oferta.franjas(DIA, List.of(), ahora)));
    }

    @Test
    void unaHoraPasadaYOcupadaSeMuestraPasada() {
        List<Turno> ocupados = List.of(turno(LocalTime.of(8, 0), LocalTime.of(9, 0)));

        assertEquals(
                "PASADA PASADA PASADA",
                estados(oferta.franjas(DIA, ocupados, DIA.plusDays(1).atStartOfDay())));
    }

    @ParameterizedTest
    @CsvSource({
        "varias horas,         08:00, 10:00, ANA-1 / ANA-1 / -",
        "dos horas a medias,   09:30, 10:15, - / ANA-1 / ANA-1",
        "dentro de una hora,   09:20, 09:40, - / ANA-1 / -",
        "pegado antes,         07:00, 08:00, - / - / -",
        "pegado después,       11:00, 12:00, - / - / -",
        "más largo que el día, 07:00, 12:00, ANA-1 / ANA-1 / ANA-1",
    })
    void cadaHoraTraeLaReservaQueLaToca(
            String caso, LocalTime desde, LocalTime hasta, String esperado) {
        List<Turno> ocupados = List.of(turno(desde, hasta));

        assertEquals(esperado, numeros(oferta.franjas(DIA, ocupados, LA_VISPERA)), caso);
    }

    @Test
    void unaHoraConVariasReservasLasTraeTodasEnElOrdenRecibido() {
        Turno ana = new Turno(LocalTime.of(9, 0), LocalTime.of(9, 30), "ANA-1", "Ana");
        Turno beto = new Turno(LocalTime.of(9, 30), LocalTime.of(10, 0), "BETO-1", "Beto");

        List<Franja> franjas = oferta.franjas(DIA, List.of(ana, beto), LA_VISPERA);

        assertEquals(List.of(ana, beto), franjas.get(1).reservas());
    }

    @Test
    void unaHoraPasadaTambienTraeSuReserva() {
        List<Turno> ocupados = List.of(turno(LocalTime.of(8, 0), LocalTime.of(9, 0)));

        List<Franja> franjas =
                oferta.franjas(DIA, ocupados, DIA.plusDays(1).atStartOfDay());

        assertEquals("ANA-1 / - / -", numeros(franjas));
    }

    @Test
    void soloSeReservaUnaHoraLibre() {
        assertTrue(franja(8, Estado.LIBRE).libre());
        assertFalse(franja(8, Estado.OCUPADA).libre());
        assertFalse(franja(8, Estado.PASADA).libre());
    }

    @Test
    void cadaEstadoTieneSuTexto() {
        assertEquals(
                List.of("Libre", "Ocupado", "Ya pasó"),
                Stream.of(Estado.values()).map(Estado::texto).toList());
    }

    private static Turno turno(LocalTime desde, LocalTime hasta) {
        return new Turno(desde, hasta, "ANA-1", "Ana");
    }

    private static Franja franja(int hora, Estado estado) {
        return new Franja(LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0), estado, List.of());
    }

    private static String estados(List<Franja> franjas) {
        return String.join(
                " ", franjas.stream().map(franja -> franja.estado().name()).toList());
    }

    private static String numeros(List<Franja> franjas) {
        return franjas.stream()
                .map(franja -> franja.reservas().stream().map(Turno::numero).toList())
                .map(numeros -> numeros.isEmpty() ? "-" : String.join(" ", numeros))
                .collect(Collectors.joining(" / "));
    }
}
