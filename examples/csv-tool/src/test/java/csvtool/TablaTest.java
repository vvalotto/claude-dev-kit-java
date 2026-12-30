package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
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

    /** US-003, tarea T3. Casos: docs/plans/US-003-test-design.md. */
    @Nested
    @DisplayName("ordenar")
    class Ordenar {

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "textos, Marta|Ana|Luis, Ana|Luis|Marta",
            "números, 10|9|-1|9.5, -1|9|9.5|10",
            "números y textos mezclados, 9|A1|10, 10|9|A1",
            "vacíos en columna numérica, |10||9, 9|10||",
            "vacíos en columna de texto, |Luis||Ana, Ana|Luis||",
            "una sola fila, Ana, Ana",
            "todos vacíos, '|', '|'"
        })
        void ordenaDeMenorAMayorConLosVaciosAlFinal(
                String caso, String valores, String esperados) {
            Tabla ordenada = deUnaColumna(valores).ordenar("valor");
            assertEquals(deUnaColumna(esperados), ordenada);
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "textos iguales, b, a, a",
            "números iguales escritos distinto, 10, 9.0, 9",
            "vacíos, '', '', ''"
        })
        void losEmpatesConservanElOrdenOriginal(
                String caso, String mayor, String empateUno, String empateDos) {
            List<String> ultima = List.of("Zoe", mayor);
            List<String> primera = List.of("Marta", empateUno);
            List<String> segunda = List.of("Ana", empateDos);
            List<List<String>> esperadas =
                    mayor.isEmpty()
                            ? List.of(ultima, primera, segunda)
                            : List.of(primera, segunda, ultima);

            Tabla tabla = new Tabla(COLUMNAS, List.of(ultima, primera, segunda));

            assertEquals(new Tabla(COLUMNAS, esperadas), tabla.ordenar("ciudad"));
        }

        @Test
        void sinFilasQuedaIgual() {
            Tabla vacia = new Tabla(COLUMNAS, List.of());
            assertEquals(vacia, vacia.ordenar("ciudad"));
        }

        @Test
        void rechazaUnaColumnaInexistente() {
            Tabla tabla = new Tabla(COLUMNAS, List.of(ANA, LUIS));
            ErrorCsv error = assertThrows(ErrorCsv.class, () -> tabla.ordenar("edad"));
            assertTrue(error.getMessage().contains("edad"), error.getMessage());
        }

        private static Tabla deUnaColumna(String valores) {
            return new Tabla(
                    List.of("valor"),
                    Stream.of(valores.split("\\|", -1)).map(List::of).toList());
        }
    }

    /** US-003, tarea T3. Casos: docs/plans/US-003-test-design.md. */
    @Nested
    @DisplayName("elegir")
    class Elegir {

        private Tabla tabla() {
            return new Tabla(
                    List.of("nombre", "edad", "ciudad"),
                    List.of(List.of("Ana", "30", "Paraná"), List.of("Luis", "25", "Santa Fe")));
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "algunas en otro orden, ciudad|nombre, Paraná|Ana, Santa Fe|Luis",
            "todas, nombre|edad|ciudad, Ana|30|Paraná, Luis|25|Santa Fe",
            "una sola, edad, 30, 25",
            "una repetida, edad|edad, 30|30, 25|25"
        })
        void conservaSoloLasColumnasPedidasEnEseOrden(
                String caso, String nombres, String primera, String segunda) {
            assertEquals(
                    new Tabla(lista(nombres), List.of(lista(primera), lista(segunda))),
                    tabla().elegir(lista(nombres)));
        }

        @Test
        void sinFilasConservaLasColumnasPedidas() {
            Tabla vacia = new Tabla(COLUMNAS, List.of());
            assertEquals(
                    new Tabla(List.of("ciudad"), List.of()), vacia.elegir(List.of("ciudad")));
        }

        @Test
        void nombraLaPrimeraColumnaInexistente() {
            List<String> nombres = List.of("nombre", "altura", "peso");
            ErrorCsv error = assertThrows(ErrorCsv.class, () -> tabla().elegir(nombres));
            assertTrue(error.getMessage().contains("altura"), error.getMessage());
            assertFalse(error.getMessage().contains("peso"), error.getMessage());
        }

        private static List<String> lista(String valores) {
            return List.of(valores.split("\\|"));
        }
    }
}
