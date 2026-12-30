package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** CsvTool usa Combinador. Casos: docs/plans/US-002-test-design.md. */
class CsvToolCombinadorIT {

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
    void combinaYEscribeLaSalida() throws IOException {
        Files.writeString(carpeta.resolve("a.csv"), "nombre,edad\nAna,30\n");
        Files.writeString(carpeta.resolve("b.csv"), "nombre,edad\nLuis,25\n");

        assertEquals(0, programa.ejecutar("merge", "a.csv", "b.csv", "salida.csv"));

        assertTrue(salida.toString(StandardCharsets.UTF_8).contains("2 filas"));
        assertEquals(
                "nombre,edad\nAna,30\nLuis,25\n",
                Files.readString(carpeta.resolve("salida.csv")));
    }

    @Test
    void encabezadosDistintosNoEscribeLaSalida() throws IOException {
        Files.writeString(carpeta.resolve("a.csv"), "nombre,edad\nAna,30\n");
        Files.writeString(carpeta.resolve("d.csv"), "nombre,ciudad\nJuana,Rosario\n");

        assertEquals(1, programa.ejecutar("merge", "a.csv", "d.csv", "salida.csv"));

        String error = errores.toString(StandardCharsets.UTF_8);
        assertTrue(error.contains("d.csv"), error);
        assertFalse(Files.exists(carpeta.resolve("salida.csv")));
    }
}
