package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tarea T2. Casos: docs/plans/US-002-test-design.md. */
class CombinadorTest {

    @Nested
    @DisplayName("combinar")
    class Combinar {

        @Test
        void combinaFilasDeTablasConLasMismasColumnas() {
            Tabla a = new Tabla(List.of("nombre", "edad"), List.of(List.of("Ana", "30")));
            Tabla b = new Tabla(List.of("nombre", "edad"), List.of(List.of("Luis", "25")));

            Tabla resultado = Combinador.combinar(List.of("a.csv", "b.csv"), List.of(a, b));

            assertEquals(List.of("nombre", "edad"), resultado.columnas());
            assertEquals(
                    List.of(List.of("Ana", "30"), List.of("Luis", "25")), resultado.filas());
        }

        @Test
        void unaSolaTablaSeDevuelveTalCual() {
            Tabla a = new Tabla(List.of("nombre"), List.of(List.of("Ana")));

            Tabla resultado = Combinador.combinar(List.of("a.csv"), List.of(a));

            assertEquals(a, resultado);
        }

        @Test
        void unaTablaIntermediaConColumnasDistintasNombraElPrimerArchivoDistinto() {
            Tabla a = new Tabla(List.of("nombre", "edad"), List.of(List.of("Ana", "30")));
            Tabla b = new Tabla(List.of("nombre", "edad"), List.of(List.of("Luis", "25")));
            Tabla c = new Tabla(List.of("nombre", "ciudad"), List.of(List.of("Juana", "Rosario")));

            ErrorCsv error =
                    assertThrows(
                            ErrorCsv.class,
                            () ->
                                    Combinador.combinar(
                                            List.of("a.csv", "b.csv", "c.csv"),
                                            List.of(a, b, c)));

            assertTrue(error.getMessage().contains("c.csv"));
        }
    }
}
