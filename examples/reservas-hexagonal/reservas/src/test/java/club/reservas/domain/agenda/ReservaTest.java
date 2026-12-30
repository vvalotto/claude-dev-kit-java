package club.reservas.domain.agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Tarea T3. Casos: docs/plans/US-001-test-design.md. */
class ReservaTest {

    private static final Horario HORARIO = new Horario(LocalTime.of(10, 0), LocalTime.of(11, 0));

    @Test
    void aceptaUnNombre() {
        assertEquals("Ana", new Reserva("r-1", HORARIO, "Ana").nombre());
    }

    @ParameterizedTest(name = "«{0}»")
    @ValueSource(strings = {"", "  "})
    void rechazaUnNombreVacio(String nombre) {
        ReservaRechazada error =
                assertThrows(ReservaRechazada.class, () -> new Reserva("r-1", HORARIO, nombre));
        assertTrue(error.getMessage().contains("nombre"), error.getMessage());
    }
}
