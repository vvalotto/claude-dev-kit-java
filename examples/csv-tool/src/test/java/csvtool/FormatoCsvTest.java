package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Tarea T3. Casos: docs/plans/US-001-test-design.md. */
class FormatoCsvTest {

    private static final List<String> AB = List.of("a", "b");

    private static Tabla tabla(List<List<String>> filas) {
        return new Tabla(AB, filas);
    }

    @Nested
    @DisplayName("leer")
    class Leer {

        static Stream<Arguments> validos() {
            return Stream.of(
                    Arguments.of("valores simples", "a,b\n1,2\n", List.of(List.of("1", "2"))),
                    Arguments.of("coma", "a,b\n\"1,5\",2\n", List.of(List.of("1,5", "2"))),
                    Arguments.of("comilla", "a,b\n\"di \"\"x\"\"\",2\n",
                            List.of(List.of("di \"x\"", "2"))),
                    Arguments.of("salto", "a,b\n\"1\n5\",2\n", List.of(List.of("1\n5", "2"))),
                    Arguments.of("Windows", "a,b\r\n1,2\r\n", List.of(List.of("1", "2"))),
                    Arguments.of("línea vacía", "a,b\n\n1,2\n\n", List.of(List.of("1", "2"))),
                    Arguments.of("sin salto final", "a,b\n1,2", List.of(List.of("1", "2"))),
                    Arguments.of("vacío al final", "a,b\n1,", List.of(List.of("1", ""))),
                    Arguments.of("solo encabezado", "a,b", List.of()));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("validos")
        void interpreta(String caso, String texto, List<List<String>> filas) {
            assertEquals(tabla(filas), FormatoCsv.leer(texto));
        }

        @Test
        void rechazaUnTextoVacio() {
            ErrorCsv error = assertThrows(ErrorCsv.class, () -> FormatoCsv.leer(""));
            assertTrue(error.getMessage().contains("vacío"), error.getMessage());
        }

        // --- Caja blanca ---

        @Test
        void aceptaUnaComillaComoPrimerCaracter() {
            assertEquals(new Tabla(List.of("a,b"), List.of()), FormatoCsv.leer("\"a,b\""));
        }

        @Test
        void unValorVacioEntreComillasNoEsUnaLineaVacia() {
            assertEquals(
                    new Tabla(List.of("a"), List.of(List.of(""), List.of("1"))),
                    FormatoCsv.leer("a\n\"\"\n\n1\n"));
        }

        @Test
        void rechazaUnaComillaSinCerrar() {
            ErrorCsv error = assertThrows(ErrorCsv.class, () -> FormatoCsv.leer("a,b\n\"1,2\n"));
            assertTrue(error.getMessage().contains("comilla"), error.getMessage());
        }
    }

    @Nested
    @DisplayName("escribir")
    class Escribir {

        static Stream<Arguments> valores() {
            return Stream.of(
                    Arguments.of("simple", "1", "1"),
                    Arguments.of("coma", "1,5", "\"1,5\""),
                    Arguments.of("comilla", "di \"x\"", "\"di \"\"x\"\"\""),
                    Arguments.of("salto", "1\n5", "\"1\n5\""));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("valores")
        void usaComillasSoloSiHacenFalta(String caso, String valor, String escrito) {
            assertEquals(
                    "a,b\n" + escrito + ",2\n",
                    FormatoCsv.escribir(tabla(List.of(List.of(valor, "2")))));
        }

        @Test
        void sinFilasEscribeElEncabezado() {
            assertEquals("a,b\n", FormatoCsv.escribir(tabla(List.of())));
        }
    }
}
