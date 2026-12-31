package club.reservas.domain.agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tarea T4. Casos: docs/plans/US-001-test-design.md. */
class AgendaTest {

    private static final LocalDate FECHA = LocalDate.of(2027, 3, 15);
    private static final LocalDateTime AYER = LocalDateTime.of(2027, 3, 14, 9, 0);
    private static final Reserva DE_10_A_11 = reserva("r-1", "10:00", "11:00");
    private static final Reserva DE_15_A_16 = reserva("r-2", "15:00", "16:00");

    @Nested
    class Crear {

        @ParameterizedTest(name = "«{0}»")
        @ValueSource(strings = {"", "  "})
        void rechazaUnRecursoVacio(String recurso) {
            ReservaRechazada error =
                    assertThrows(
                            ReservaRechazada.class, () -> new Agenda(recurso, FECHA, List.of()));
            assertTrue(error.getMessage().contains("recurso"), error.getMessage());
        }

        @Test
        void copiaLasReservasQueRecibe() {
            List<Reserva> original = new ArrayList<>(List.of(DE_10_A_11));
            Agenda agenda = new Agenda("cancha-1", FECHA, original);
            original.clear();
            assertEquals(List.of(DE_10_A_11), agenda.reservas());
        }
    }

    @Nested
    class Reservar {

        @Test
        void aceptaEnUnaAgendaVacia() {
            Agenda agenda = agendaCon();
            agenda.reservar(DE_10_A_11, AYER);
            assertEquals(List.of(DE_10_A_11), agenda.reservas());
        }

        @Test
        void aceptaUnHorarioLibreYConservaElOrden() {
            Agenda agenda = agendaCon(DE_15_A_16);
            agenda.reservar(DE_10_A_11, AYER);
            assertEquals(List.of(DE_15_A_16, DE_10_A_11), agenda.reservas());
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "con la primera, 10:30, 11:30, 10:00 a 11:00",
            "con la segunda, 14:30, 15:30, 15:00 a 16:00"
        })
        void rechazaUnaSuperposicionYNoCambia(
                String caso, String desde, String hasta, String ocupado) {
            Agenda agenda = agendaCon(DE_10_A_11, DE_15_A_16);
            ReservaRechazada error =
                    assertThrows(
                            ReservaRechazada.class,
                            () -> agenda.reservar(reserva("r-3", desde, hasta), AYER));
            assertTrue(error.getMessage().contains(ocupado), error.getMessage());
            assertEquals(List.of(DE_10_A_11, DE_15_A_16), agenda.reservas());
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "fecha pasada, 2027-03-16T08:00",
            "límite: empezó hace un minuto, 2027-03-15T10:01"
        })
        void rechazaLoQueYaEmpezo(String caso, LocalDateTime ahora) {
            Agenda agenda = agendaCon();
            ReservaRechazada error =
                    assertThrows(
                            ReservaRechazada.class, () -> agenda.reservar(DE_10_A_11, ahora));
            assertTrue(error.getMessage().contains("ya pasó"), error.getMessage());
            assertEquals(List.of(), agenda.reservas());
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "límite: empieza ahora, 2027-03-15T10:00",
            "límite: empieza en un minuto, 2027-03-15T09:59"
        })
        void aceptaLoQueNoEmpezo(String caso, LocalDateTime ahora) {
            Agenda agenda = agendaCon();
            agenda.reservar(DE_10_A_11, ahora);
            assertEquals(List.of(DE_10_A_11), agenda.reservas());
        }
    }

    @Nested
    class Consultar {

        @Test
        void distingueLasNuevasDeLasQueYaEstaban() {
            Agenda agenda = agendaCon(DE_10_A_11);
            assertEquals(List.of(), agenda.nuevas());

            agenda.reservar(DE_15_A_16, FECHA.minusDays(1).atStartOfDay());

            assertEquals(List.of(DE_15_A_16), agenda.nuevas());
        }

        @Test
        void encuentraPorNumero() {
            assertEquals(
                    Optional.of(DE_15_A_16), agendaCon(DE_10_A_11, DE_15_A_16).reserva("r-2"));
        }

        @Test
        void encuentraSinDistinguirMayusculas() {
            assertEquals(Optional.of(DE_10_A_11), agendaCon(DE_10_A_11).reserva("R-1"));
        }

        @Test
        void noEncuentraUnNumeroAjeno() {
            assertEquals(Optional.empty(), agendaCon(DE_10_A_11).reserva("r-9"));
        }

        @Test
        void noEncuentraNadaSiEstaVacia() {
            assertEquals(Optional.empty(), agendaCon().reserva("r-1"));
        }

        @Test
        void laListaNoSePuedeCambiarDesdeAfuera() {
            List<Reserva> reservas = agendaCon(DE_10_A_11).reservas();
            assertThrows(UnsupportedOperationException.class, reservas::clear);
        }
    }

    private static Agenda agendaCon(Reserva... reservas) {
        return new Agenda("cancha-1", FECHA, List.of(reservas));
    }

    private static Reserva reserva(String numero, String desde, String hasta) {
        return new Reserva(
                numero, new Horario(LocalTime.parse(desde), LocalTime.parse(hasta)), "Ana");
    }
}
