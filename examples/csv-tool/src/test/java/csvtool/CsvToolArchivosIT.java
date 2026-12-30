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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** CsvTool usa Archivos. Casos: docs/plans/US-001-test-design.md. */
class CsvToolArchivosIT {

    @TempDir private Path carpeta;

    private final ByteArrayOutputStream errores = new ByteArrayOutputStream();
    private CsvTool programa;

    @BeforeEach
    void conectar() throws IOException {
        Files.writeString(carpeta.resolve("a.csv"), "ciudad\nParaná\n");
        Files.createDirectory(carpeta.resolve("ocupado"));
        programa =
                new CsvTool(
                        carpeta,
                        new PrintStream(new ByteArrayOutputStream()),
                        new PrintStream(errores, true, StandardCharsets.UTF_8));
    }

    @Test
    void guardaElResultadoEnUtf8() throws IOException {
        assertEquals(0, programa.ejecutar("convert", "a.csv", "a.json"));
        assertEquals(
                "[\n  {\"ciudad\": \"Paraná\"}\n]\n",
                Files.readString(carpeta.resolve("a.json"), StandardCharsets.UTF_8));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "no existe, falta.csv, a.json, No existe el archivo falta.csv",
        "no se puede leer, ocupado, a.json, No se pudo leer ocupado",
        "no se puede escribir, a.csv, ocupado, No se pudo escribir ocupado"
    })
    void explicaLosProblemasDelDisco(String caso, String entrada, String destino, String mensaje) {
        assertEquals(1, programa.ejecutar("convert", entrada, destino));
        String texto = errores.toString(StandardCharsets.UTF_8);
        assertTrue(texto.contains(mensaje), texto);
    }
}
