package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tarea T2. Casos: docs/plans/US-001-test-design.md. */
class TablaTest {

    private static final List<String> COLUMNAS = List.of("nombre", "ciudad");
    private static final List<String> ANA = List.of("Ana", "Paraná");
    private static final List<String> LUIS = List.of("Luis", "Santa Fe");

    @Nested
    @DisplayName("constructor")
    class Constructor {

        @Test
        void aceptaFilasCompletas() {
            assertEquals(List.of(ANA, LUIS), new Tabla(COLUMNAS, List.of(ANA, LUIS)).filas());
        }

        @Test
        void aceptaUnaTablaSinFilas() {
            assertEquals(List.of(), new Tabla(COLUMNAS, List.of()).filas());
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource({"valores de menos, Luis", "valores de más, Luis|Santa Fe|x"})
        void rechazaUnaFilaDeOtroLargo(String caso, String valores) {
            List<List<String>> filas = List.of(ANA, List.of(valores.split("\\|")));
            ErrorCsv error = assertThrows(ErrorCsv.class, () -> new Tabla(COLUMNAS, filas));
            assertTrue(error.getMessage().contains("fila 2"), error.getMessage());
        }

        @Test
        void noCambiaSiCambiaLaListaOriginal() {
            List<List<String>> filas = new ArrayList<>(List.of(ANA));
            Tabla tabla = new Tabla(COLUMNAS, filas);
            filas.clear();
            assertEquals(1, tabla.filas().size());
        }
    }

    @Nested
    @DisplayName("filtrar")
    class Filtrar {

        private Tabla tabla() {
            return new Tabla(COLUMNAS, List.of(ANA, LUIS));
        }

        @Test
        void conservaSoloLasFilasQueCoinciden() {
            assertEquals(
                    new Tabla(COLUMNAS, List.of(LUIS)), tabla().filtrar("ciudad", "Santa Fe"));
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource({"no está, Rosario", "difiere en mayúsculas, paraná"})
        void sinCoincidenciasQuedaVacia(String caso, String valor) {
            assertEquals(new Tabla(COLUMNAS, List.of()), tabla().filtrar("ciudad", valor));
        }

        @Test
        void rechazaUnaColumnaInexistente() {
            ErrorCsv error =
                    assertThrows(ErrorCsv.class, () -> tabla().filtrar("edad", "30"));
            assertTrue(error.getMessage().contains("edad"), error.getMessage());
            assertTrue(error.getMessage().contains("nombre, ciudad"), error.getMessage());
        }
    }
}
