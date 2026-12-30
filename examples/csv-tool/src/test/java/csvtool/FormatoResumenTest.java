package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tarea T3. Casos: docs/plans/US-002-test-design.md. */
class FormatoResumenTest {

    @Nested
    @DisplayName("escribir")
    class Escribir {

        @Test
        void sinColumnasNumericas() {
            Resumen resumen = new Resumen(3, 2, 1, List.of());

            String texto = FormatoResumen.escribir(resumen);

            assertEquals(
                    """
                    filas: 3
                    columnas: 2
                    vacíos: 1
                    """,
                    texto);
        }

        @Test
        void unaColumnaNumerica() {
            Resumen resumen =
                    new Resumen(
                            2,
                            1,
                            0,
                            List.of(new Resumen.ColumnaNumerica("edad", 27.5, 25.0, 30.0)));

            String texto = FormatoResumen.escribir(resumen);

            assertEquals(
                    """
                    filas: 2
                    columnas: 1
                    vacíos: 0
                    edad: promedio 27.50, mínimo 25.00, máximo 30.00
                    """,
                    texto);
        }

        @Test
        void variasColumnasNumericasConservanElOrden() {
            Resumen resumen =
                    new Resumen(
                            3,
                            3,
                            2,
                            List.of(
                                    new Resumen.ColumnaNumerica("edad", 27.5, 25.0, 30.0),
                                    new Resumen.ColumnaNumerica("puntaje", 8.75, 8.5, 9.0)));

            String texto = FormatoResumen.escribir(resumen);

            assertEquals(
                    """
                    filas: 3
                    columnas: 3
                    vacíos: 2
                    edad: promedio 27.50, mínimo 25.00, máximo 30.00
                    puntaje: promedio 8.75, mínimo 8.50, máximo 9.00
                    """,
                    texto);
        }

        @Test
        void redondeaAdosDecimales() {
            Resumen resumen =
                    new Resumen(
                            3,
                            1,
                            0,
                            List.of(
                                    new Resumen.ColumnaNumerica(
                                            "nota", 27.666, 25.001, 30.005)));

            String texto = FormatoResumen.escribir(resumen);

            assertEquals(
                    """
                    filas: 3
                    columnas: 1
                    vacíos: 0
                    nota: promedio 27.67, mínimo 25.00, máximo 30.01
                    """,
                    texto);
        }

        @Test
        void resumenSinFilasNiVacios() {
            Resumen resumen = new Resumen(0, 2, 0, List.of());

            String texto = FormatoResumen.escribir(resumen);

            assertEquals(
                    """
                    filas: 0
                    columnas: 2
                    vacíos: 0
                    """,
                    texto);
        }
    }
}
