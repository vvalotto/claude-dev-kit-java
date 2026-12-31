package mostrador.ui.agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tarea T4. Casos: docs/plans/US-001-test-design.md. */
class FechaCortaTest {

    @ParameterizedTest
    @CsvSource({
        "16/03/2027, 16/03/2027",
        "' 6/4/2027 ', 06/04/2027",
        "30/02/2027, 15/03/2027",
        "mañana, 15/03/2027",
        "'', 15/03/2027",
    })
    void siNoEsUnaFechaQuedaLaAnterior(String escrito, String esperado) {
        LocalDate dia = FechaCorta.dia(escrito, () -> LocalDate.of(2027, 3, 15));
        assertEquals(esperado, FechaCorta.texto(dia));
    }

    @Test
    void sinDiaNoHayTexto() {
        assertEquals("", FechaCorta.texto(null));
    }
}
