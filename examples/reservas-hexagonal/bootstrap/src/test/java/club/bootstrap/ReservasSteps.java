package club.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.domain.agenda.Agendas;
import club.reservas.infrastructure.persistence.AgendasEnArchivo;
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
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Pasos de los escenarios de reservas: US-001 y US-002. */
public class ReservasSteps {

    private static final String CONFIRMADA = "Reserva confirmada: ";

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errores = new ByteArrayOutputStream();
    private Path archivo;
    private Agendas agendas;
    private Clock reloj;
    private int codigo;
    private String numero;
    private final List<Integer> codigos = new ArrayList<>();

    @Before
    public void crearArchivo() throws IOException {
        archivo = Files.createTempDirectory("club").resolve("reservas.txt");
        agendas = new AgendasEnArchivo(archivo);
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

    @Given("una base de datos vacía")
    public void baseVacia() throws IOException, SQLException {
        agendas = Club.agendas(BaseDePrueba.vacia());
    }

    @Given("una base de datos que no responde, con la contraseña {string}")
    public void baseQueNoResponde(String contrasena) {
        agendas = Club.agendas("jdbc:postgresql://localhost:1/club?password=" + contrasena);
    }

    @When("reservo {string} el {string} de {string} a {string} a nombre de {string}")
    public void reservo(String recurso, String fecha, String desde, String hasta, String nombre) {
        ejecutar("reservar", recurso, fecha, desde, hasta, nombre);
    }

    @When("consulto esa reserva")
    public void consultoEsa() {
        consulto(numero);
    }

    @When("consulto esa reserva desde otra computadora")
    public void consultoDesdeOtra() {
        assertTrue(Files.notExists(archivo), "se guardó en el archivo y no en la base");
        consulto(numero);
    }

    @When("{int} personas reservan a la vez {string} el {string} de {string} a {string}")
    public void reservanALaVez(
            int personas, String recurso, String fecha, String desde, String hasta)
            throws InterruptedException, ExecutionException {
        CyclicBarrier largada = new CyclicBarrier(personas);
        Callable<Integer> reservar =
                () -> {
                    largada.await(10, TimeUnit.SECONDS);
                    return new Club(agendas, reloj)
                            .atender(
                                    flujo(new ByteArrayOutputStream()),
                                    flujo(errores),
                                    "reservar",
                                    recurso,
                                    fecha,
                                    desde,
                                    hasta,
                                    "Ana");
                };
        try (ExecutorService hilos = Executors.newFixedThreadPool(personas)) {
            for (Future<Integer> uno : hilos.invokeAll(Collections.nCopies(personas, reservar))) {
                codigos.add(uno.get());
            }
        }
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

    @Then("se confirma {int} y se rechazan {int} con un error que nombra {string}")
    public void seConfirma(int confirmadas, int rechazadas, String dato) {
        assertEquals(confirmadas, Collections.frequency(codigos, 0), texto(errores));
        List<String> motivos = texto(errores).lines().toList();
        assertEquals(rechazadas, motivos.size());
        assertTrue(motivos.stream().allMatch(motivo -> motivo.contains(dato)), texto(errores));
    }

    @Then("el error no muestra {string}")
    public void noMuestra(String dato) {
        assertFalse(texto(errores).contains(dato), texto(errores));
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
                new Club(agendas, reloj)
                        .atender(flujo(salida), flujo(errores), args);
    }

    private static PrintStream flujo(ByteArrayOutputStream bytes) {
        return new PrintStream(bytes, true, StandardCharsets.UTF_8);
    }

    private static String texto(ByteArrayOutputStream bytes) {
        return bytes.toString(StandardCharsets.UTF_8).strip();
    }
}
