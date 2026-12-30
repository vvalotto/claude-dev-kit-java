package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tarea T1. Casos: docs/plans/US-003-test-design.md. */
class ColumnaTest {

    @Nested
    @DisplayName("constructor")
    class Constructor {

        @Test
        void noCambiaSiCambiaLaListaOriginal() {
            List<String> valores = new ArrayList<>(List.of("30"));
            Columna columna = new Columna("edad", valores);
            valores.clear();
            assertEquals(List.of("30"), columna.valores());
        }
    }

    @Nested
    @DisplayName("esNumerica")
    class EsNumerica {

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "todos números, 30|-2|8.5",
            "números y vacíos, |30||25",
            "un solo valor, 30",
            "signo y exponente, +3|1.5E+3",
            "sin cero adelante, .5",
            "con espacios, ' 30'"
        })
        void esNumericaSiTodosLosNoVaciosSonNumeros(String caso, String valores) {
            assertTrue(columna(valores).esNumerica());
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "todos textos, Ana|Luis",
            "número y después texto, 30|A1",
            "texto y después número, A1|30",
            "NaN, 30|NaN",
            "infinito, 30|Infinity",
            "sufijo de Java, 10d|5f",
            "hexadecimal, 0x1p3",
            "fuera de rango, 1e999",
            "todos vacíos, '|'",
            "un solo vacío, ''"
        })
        void noEsNumericaSiHayTextosONoHayValores(String caso, String valores) {
            assertFalse(columna(valores).esNumerica());
        }

        @Test
        void sinValoresNoEsNumerica() {
            assertFalse(new Columna("edad", List.of()).esNumerica());
        }

        private static Columna columna(String valores) {
            return new Columna("edad", List.of(valores.split("\\|", -1)));
        }
    }
}
