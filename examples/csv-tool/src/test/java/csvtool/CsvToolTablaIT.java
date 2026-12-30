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
import org.junit.jupiter.params.provider.ValueSource;

/** CsvTool usa Tabla para sort y select. Casos: docs/plans/US-003-test-design.md. */
class CsvToolTablaIT {

    @TempDir private Path carpeta;

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errores = new ByteArrayOutputStream();
    private CsvTool programa;

    @BeforeEach
    void conectar() throws IOException {
        programa =
                new CsvTool(
                        carpeta,
                        new PrintStream(salida, true, StandardCharsets.UTF_8),
                        new PrintStream(errores, true, StandardCharsets.UTF_8));
        Files.writeString(
                carpeta.resolve("entrada.csv"),
                "nombre,edad,ciudad\nAna,10,Paraná\nLuis,,\"Rosario, SF\"\nMarta,9,Paraná\n");
    }

    @Test
    void sortMuestraLasFilasOrdenadas() {
        assertEquals(0, programa.ejecutar("sort", "entrada.csv", "edad"));

        assertEquals(
                """
                nombre,edad,ciudad
                Marta,9,Paraná
                Ana,10,Paraná
                Luis,,"Rosario, SF"
                """,
                texto(salida));
    }

    @Test
    void selectMuestraLasColumnasPedidas() {
        assertEquals(0, programa.ejecutar("select", "entrada.csv", "ciudad", "nombre"));

        assertEquals(
                """
                ciudad,nombre
                Paraná,Ana
                "Rosario, SF",Luis
                Paraná,Marta
                """,
                texto(salida));
    }

    @ParameterizedTest
    @ValueSource(strings = {"sort", "select"})
    void nombraLaColumnaInexistenteYNoMuestraNada(String comando) {
        assertEquals(1, programa.ejecutar(comando, "entrada.csv", "altura"));

        assertTrue(texto(errores).contains("altura"), texto(errores));
        assertEquals("", texto(salida));
    }

    @ParameterizedTest
    @ValueSource(strings = {"sort", "select"})
    void sinColumnaMuestraLaAyuda(String comando) {
        assertEquals(1, programa.ejecutar(comando, "entrada.csv"));

        assertTrue(texto(errores).contains("Uso: csvtool"), texto(errores));
    }

    private static String texto(ByteArrayOutputStream datos) {
        return datos.toString(StandardCharsets.UTF_8);
    }
}
