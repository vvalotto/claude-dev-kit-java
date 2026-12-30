package club.reservas.domain.agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tarea T2. Casos: docs/plans/US-001-test-design.md. */
class HorarioTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({"termina antes, 11:00, 10:00", "límite: termina al empezar, 10:00, 10:00"})
    void rechazaUnHorarioQueNoTerminaDespues(String caso, LocalTime desde, LocalTime hasta) {
        ReservaRechazada error =
                assertThrows(ReservaRechazada.class, () -> new Horario(desde, hasta));
        assertTrue(error.getMessage().contains(desde + " a " + hasta), error.getMessage());
    }

    @Test
    void aceptaUnHorarioDeUnMinuto() {
        assertEquals("10:00 a 10:01", horario("10:00", "10:01").toString());
    }

    @Test
    void seMuestraConDosDigitos() {
        assertEquals("09:05 a 10:00", horario("09:05", "10:00").toString());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "anterior, 08:00, 09:00, false",
        "posterior, 13:00, 14:00, false",
        "se cruza al principio, 09:00, 11:00, true",
        "se cruza al final, 11:00, 13:00, true",
        "adentro, 10:30, 11:30, true",
        "lo contiene, 09:00, 13:00, true",
        "idéntico, 10:00, 12:00, true",
        "límite: termina cuando el otro empieza, 09:00, 10:00, false",
        "límite: empieza cuando el otro termina, 12:00, 13:00, false",
        "límite: un minuto en común al principio, 09:00, 10:01, true",
        "límite: un minuto en común al final, 11:59, 13:00, true"
    })
    void detectaLaSuperposicion(String caso, String desde, String hasta, boolean esperado) {
        assertEquals(esperado, horario("10:00", "12:00").seSuperponeCon(horario(desde, hasta)));
    }

    private static Horario horario(String desde, String hasta) {
        return new Horario(LocalTime.parse(desde), LocalTime.parse(hasta));
    }
}
