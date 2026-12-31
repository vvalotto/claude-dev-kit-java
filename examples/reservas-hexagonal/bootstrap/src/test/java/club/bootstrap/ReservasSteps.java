package club.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Pasos de los escenarios de reservas: US-001 a US-004. */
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
    private List<String> ocupados;

    @Before
    public void crearArchivo() throws IOException {
        archivo = Files.createTempDirectory("club").resolve("reservas.txt");
        agendas = new AgendasEnArchivo(archivo);
    }

    @After
    public void borrarArchivo() throws IOException {
        try (Stream<Path> archivos = Files.list(archivo.getParent())) {
            for (Path uno : archivos.toList()) {
                Files.delete(uno);
            }
        }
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
        String[] pedido = {"reservar", recurso, fecha, desde, hasta, "Ana"};
        aLaVez(Collections.nCopies(personas, pedido));
    }

    @When("{int} personas reservan a la vez una hora distinta de {string} el {string}")
    public void reservanHorasDistintas(int personas, String recurso, String fecha)
            throws InterruptedException, ExecutionException {
        ocupados =
                IntStream.range(0, personas)
                        .mapToObj(orden -> "%d:00 a %d:00".formatted(10 + orden, 11 + orden))
                        .toList();
        aLaVez(
                ocupados.stream()
                        .map(horario -> horario.split(" a "))
                        .map(horas -> pedido(recurso, fecha, horas))
                        .toList());
        consultoAgenda(recurso, fecha);
    }

    @When("consulto la agenda de {string} del {string}")
    public void consultoAgenda(String recurso, String fecha) {
        ejecutar("agenda", recurso, fecha);
    }

    @Then("se muestra {string}")
    public void seMuestra(String esperado) {
        assertEquals(0, codigo, texto(errores));
        assertEquals(esperado, texto(salida));
    }

    @Then("se confirman todas y ninguna se pierde")
    public void seConfirmanTodas() {
        assertEquals(Collections.nCopies(ocupados.size(), 0), codigos, texto(errores));
        assertTrue(texto(salida)
                        .replaceAll(" \\([^)]*\\)", "")
                        .endsWith(String.join(", ", ocupados)), texto(salida));
    }

    @Then("sus códigos van de {string} a {string}")
    public void susCodigos(String primero, String ultimo) {
        List<String> codigosVistos =
                Pattern.compile("\\((\\S+), ")
                        .matcher(texto(salida))
                        .results()
                        .map(hallado -> hallado.group(1))
                        .sorted()
                        .toList();
        assertEquals(ocupados.size(), Set.copyOf(codigosVistos).size(), texto(salida));
        assertEquals(primero, codigosVistos.getFirst());
        assertEquals(ultimo, codigosVistos.getLast());
    }

    @Given("una reserva anterior con el número {string}")
    public void reservaAnterior(String largo) {
        Horario horario = new Horario(LocalTime.of(10, 0), LocalTime.of(11, 0));
        Agenda agenda = agendas.de("cancha-1", LocalDate.of(2027, 3, 15));
        agenda.reservar(new Reserva(largo, horario, "Ana"), LocalDateTime.now(reloj));
        agendas.guardar(agenda);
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

    private static String[] pedido(String recurso, String fecha, String... horas) {
        return new String[] {"reservar", recurso, fecha, horas[0], horas[1], "Ana"};
    }

    /** Todos los pedidos salen juntos, cada uno en su hilo. */
    private void aLaVez(List<String[]> pedidos) throws InterruptedException, ExecutionException {
        CyclicBarrier largada = new CyclicBarrier(pedidos.size());
        List<Callable<Integer>> tareas =
                pedidos.stream().map(pedido -> tarea(largada, pedido)).toList();
        try (ExecutorService hilos = Executors.newFixedThreadPool(pedidos.size())) {
            for (Future<Integer> uno : hilos.invokeAll(tareas)) {
                codigos.add(uno.get());
            }
        }
    }

    private Callable<Integer> tarea(CyclicBarrier largada, String... pedido) {
        return () -> {
            largada.await(10, TimeUnit.SECONDS);
            return new Club(agendas, reloj)
                    .atender(flujo(new ByteArrayOutputStream()), flujo(errores), pedido);
        };
    }

    private static PrintStream flujo(ByteArrayOutputStream bytes) {
        return new PrintStream(bytes, true, StandardCharsets.UTF_8);
    }

    private static String texto(ByteArrayOutputStream bytes) {
        return bytes.toString(StandardCharsets.UTF_8).strip();
    }
}
