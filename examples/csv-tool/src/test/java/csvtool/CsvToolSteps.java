package csvtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Pasos de la línea de comandos. Los usan todos los .feature. */
public class CsvToolSteps {

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errores = new ByteArrayOutputStream();
    private Path carpeta;
    private int codigo;

    @Before
    public void crearCarpeta() throws IOException {
        carpeta = Files.createTempDirectory("csvtool");
    }

    @After
    public void borrarCarpeta() throws IOException {
        try (Stream<Path> archivos = Files.walk(carpeta)) {
            for (Path archivo : archivos.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(archivo);
            }
        }
    }

    @Given("un archivo {string} con:")
    public void unArchivoCon(String nombre, String contenido) throws IOException {
        Files.writeString(carpeta.resolve(nombre), contenido + "\n");
    }

    @Given("un directorio de trabajo vacío")
    public void unDirectorioDeTrabajoVacio() {
        // la carpeta ya se crea vacía en @Before; no hace falta nada más
    }

    @When("^ejecuto:(.*)$")
    public void ejecuto(String comando) {
        CsvTool programa =
                new CsvTool(
                        carpeta,
                        new PrintStream(salida, true, StandardCharsets.UTF_8),
                        new PrintStream(errores, true, StandardCharsets.UTF_8));
        String argumentos = comando.strip();
        codigo =
                programa.ejecutar(
                        argumentos.isEmpty() ? new String[0] : argumentos.split("\\s+"));
    }

    @Then("termina con código {int}")
    public void terminaConCodigo(int esperado) {
        assertEquals(esperado, codigo);
    }

    @Then("la salida contiene {string}")
    public void laSalidaContiene(String texto) {
        assertTrue(texto(salida).contains(texto), texto(salida));
    }

    @Then("la salida es:")
    public void laSalidaEs(String esperado) {
        assertEquals(esperado + "\n", texto(salida));
    }

    @Then("la salida no contiene {string}")
    public void laSalidaNoContiene(String texto) {
        assertFalse(texto(salida).contains(texto), texto(salida));
    }

    @Then("el error contiene {string}")
    public void elErrorContiene(String texto) {
        assertTrue(texto(errores).contains(texto), texto(errores));
    }

    @Then("el archivo {string} contiene:")
    public void elArchivoContiene(String nombre, String esperado) throws IOException {
        assertEquals(esperado + "\n", Files.readString(carpeta.resolve(nombre)));
    }

    @Then("no existe el archivo {string}")
    public void noExisteElArchivo(String nombre) {
        assertTrue(Files.notExists(carpeta.resolve(nombre)), nombre);
    }

    @Then("se muestran los comandos {string} y {string}")
    public void seMuestranLosComandos(String primero, String segundo) {
        String ayuda = texto(salida) + texto(errores);
        List.of(primero, segundo)
                .forEach(comando -> assertTrue(ayuda.contains("  " + comando + " "), ayuda));
    }

    private static String texto(ByteArrayOutputStream datos) {
        return datos.toString(StandardCharsets.UTF_8);
    }
}
