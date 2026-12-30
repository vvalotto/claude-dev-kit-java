package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tarea T1. Casos: docs/plans/US-002-test-design.md. */
class ResumenTest {

    @Nested
    @DisplayName("de")
    class De {

        @Test
        void columnaNumericaSinValoresVacios() {
            Tabla tabla = new Tabla(List.of("edad"), List.of(List.of("30"), List.of("25")));

            Resumen resumen = Resumen.de(tabla);

            assertEquals(
                    List.of(new Resumen.ColumnaNumerica("edad", 27.5, 25.0, 30.0)),
                    resumen.numericas());
        }

        @Test
        void columnaNumericaConAlgunValorVacio() {
            Tabla tabla =
                    new Tabla(
                            List.of("edad"),
                            List.of(List.of("30"), List.of(""), List.of("25")));

            Resumen resumen = Resumen.de(tabla);

            assertEquals(
                    List.of(new Resumen.ColumnaNumerica("edad", 27.5, 25.0, 30.0)),
                    resumen.numericas());
        }

        @Test
        void columnaTotalmenteVaciaNoEsNumerica() {
            Tabla tabla = new Tabla(List.of("telefono"), List.of(List.of(""), List.of("")));

            Resumen resumen = Resumen.de(tabla);

            assertTrue(resumen.numericas().isEmpty());
        }

        @Test
        void columnaDeTextoNoEsNumerica() {
            Tabla tabla = new Tabla(List.of("nombre"), List.of(List.of("Ana"), List.of("Luis")));

            Resumen resumen = Resumen.de(tabla);

            assertTrue(resumen.numericas().isEmpty());
        }

        @Test
        void columnaConTextoYNumerosMezcladosNoEsNumerica() {
            Tabla tabla = new Tabla(List.of("dato"), List.of(List.of("30"), List.of("hola")));

            Resumen resumen = Resumen.de(tabla);

            assertTrue(resumen.numericas().isEmpty());
        }

        @Test
        void tablaSinFilas() {
            Tabla tabla = new Tabla(List.of("nombre", "edad"), List.of());

            Resumen resumen = Resumen.de(tabla);

            assertEquals(0, resumen.filas());
            assertEquals(2, resumen.columnas());
            assertEquals(0, resumen.vacios());
            assertTrue(resumen.numericas().isEmpty());
        }
    }
}
