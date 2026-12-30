package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

/** CsvTool usa FormatoCsv. Casos: docs/plans/US-001-test-design.md. */
class CsvToolFormatoCsvIT {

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
    void filtraConElFormatoOriginal() throws IOException {
        Files.writeString(carpeta.resolve("a.csv"), "a,b\n\"1,5\",x\n2,y\n");
        assertEquals(0, programa.ejecutar("filter", "a.csv", "a", "1,5"));
        assertEquals("a,b\n\"1,5\",x\n", salida.toString(StandardCharsets.UTF_8));
    }

    @Test
    void explicaUnArchivoMalEscrito() throws IOException {
        Files.writeString(carpeta.resolve("a.csv"), "a,b\n1\n");
        assertEquals(1, programa.ejecutar("filter", "a.csv", "a", "1"));
        String texto = errores.toString(StandardCharsets.UTF_8);
        assertTrue(texto.contains("La fila 1 tiene 1 valores"), texto);
    }
}
