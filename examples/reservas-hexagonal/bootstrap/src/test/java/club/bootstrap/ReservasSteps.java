package club.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/** Pasos de US-001-reservar-un-recurso.feature. */
public class ReservasSteps {

    private static final String CONFIRMADA = "Reserva confirmada: ";

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errores = new ByteArrayOutputStream();
    private Path archivo;
    private Clock reloj;
    private int codigo;
    private String numero;

    @Before
    public void crearArchivo() throws IOException {
        archivo = Files.createTempDirectory("club").resolve("reservas.txt");
    }

    @After
    public void borrarArchivo() throws IOException {
        Files.deleteIfExists(archivo);
        Files.delete(archivo.getParent());
    }

    @Given("que ahora es {string}")
    public void ahoraEs(String momento) {
        reloj = Clock.fixed(LocalDateTime.parse(momento).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    }

    @Given("que {string} está reservada el {string} de {string} a {string}")
    public void yaReservada(String recurso, String fecha, String desde, String hasta) {
        reservo(recurso, fecha, desde, hasta, "Ana");
        quedaConfirmada();
        numero = texto(salida).substring(CONFIRMADA.length());
    }

    @When("reservo {string} el {string} de {string} a {string} a nombre de {string}")
    public void reservo(String recurso, String fecha, String desde, String hasta, String nombre) {
        ejecutar("reservar", recurso, fecha, desde, hasta, nombre);
    }

    @When("consulto esa reserva")
    public void consultoEsa() {
        consulto(numero);
    }

    @When("consulto la reserva {string}")
    public void consulto(String otro) {
        ejecutar("ver", otro);
    }

    @Then("la reserva queda confirmada con un número")
    public void quedaConfirmada() {
        assertEquals(0, codigo, texto(errores));
        assertTrue(texto(salida).matches(CONFIRMADA + "\\S+"), texto(salida));
    }

    @Then("se rechaza con un error que nombra {string}")
    public void seRechaza(String dato) {
        assertEquals(1, codigo);
        assertEquals("", texto(salida));
        assertTrue(texto(errores).contains(dato), texto(errores));
    }

    @Then("se muestran {string}, {string}, {string} y el nombre de quien reservó")
    public void seMuestran(String recurso, String fecha, String horario) {
        assertEquals(0, codigo, texto(errores));
        for (String dato : new String[] {recurso, fecha, horario, "Ana"}) {
            assertTrue(texto(salida).contains(dato), texto(salida));
        }
    }

    /** Crea un Club nuevo cada vez, como en cada ejecución del programa. */
    private void ejecutar(String... args) {
        salida.reset();
        errores.reset();
        codigo =
                new Club(archivo, reloj)
                        .atender(
                                new PrintStream(salida, true, StandardCharsets.UTF_8),
                                new PrintStream(errores, true, StandardCharsets.UTF_8),
                                args);
    }

    private static String texto(ByteArrayOutputStream bytes) {
        return bytes.toString(StandardCharsets.UTF_8).strip();
    }
}
