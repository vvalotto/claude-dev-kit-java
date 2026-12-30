package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** CsvTool usa Resumen y FormatoResumen. Casos: docs/plans/US-002-test-design.md. */
class CsvToolResumenIT {

    @TempDir private Path carpeta;

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errores = new ByteArrayOutputStream();
    private CsvTool programa;

    @BeforeEach
    void conectar() {
        programa =
                new CsvTool(
                        carpeta,
                        new PrintStream(salida, true, StandardCharsets.UTF_8),
                        new PrintStream(errores, true, StandardCharsets.UTF_8));
    }

    @Test
    void muestraElResumenDeLaTabla() throws IOException {
        Files.writeString(carpeta.resolve("entrada.csv"), "nombre,edad\nAna,30\nLuis,25\n");

        assertEquals(0, programa.ejecutar("stats", "entrada.csv"));

        assertEquals(
                """
                filas: 2
                columnas: 2
                vacíos: 0
                edad: promedio 27.50, mínimo 25.00, máximo 30.00
                """,
                salida.toString(StandardCharsets.UTF_8));
    }

    @Test
    void tablaSinFilasNoMuestraColumnasNumericas() throws IOException {
        Files.writeString(carpeta.resolve("entrada.csv"), "nombre,edad\n");

        assertEquals(0, programa.ejecutar("stats", "entrada.csv"));

        assertEquals(
                """
                filas: 0
                columnas: 2
                vacíos: 0
                """,
                salida.toString(StandardCharsets.UTF_8));
    }
}
