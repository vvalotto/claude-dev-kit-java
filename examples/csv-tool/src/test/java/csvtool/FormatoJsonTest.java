package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Tarea T4. Casos: docs/plans/US-001-test-design.md. */
class FormatoJsonTest {

    private static String escribir(List<List<String>> filas) {
        return FormatoJson.escribir(new Tabla(List.of("a", "b"), filas));
    }

    @Nested
    @DisplayName("escribir")
    class Escribir {

        @Test
        void sinFilasEsUnaListaVacia() {
            assertEquals("[]\n", escribir(List.of()));
        }

        @Test
        void poneUnObjetoPorLinea() {
            assertEquals(
                    "[\n  {\"a\": \"1\", \"b\": \"2\"},\n  {\"a\": \"3\", \"b\": \"\"}\n]\n",
                    escribir(List.of(List.of("1", "2"), List.of("3", ""))));
        }

        static Stream<Arguments> valores() {
            return Stream.of(
                    Arguments.of("comilla", "di \"x\"", "di \\\"x\\\""),
                    Arguments.of("barra invertida", "c:\\x", "c:\\\\x"),
                    Arguments.of("salto y tabulación", "1\n2\t3\r", "1\\n2\\t3\\r"),
                    Arguments.of("control", "\u0001", "\\u0001"),
                    Arguments.of("acentos", "Paraná", "Paraná"));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("valores")
        void escapaLoQueJsonExige(String caso, String valor, String escrito) {
            assertEquals(
                    "[\n  {\"a\": \"" + escrito + "\", \"b\": \"2\"}\n]\n",
                    escribir(List.of(List.of(valor, "2"))));
        }
    }
}
