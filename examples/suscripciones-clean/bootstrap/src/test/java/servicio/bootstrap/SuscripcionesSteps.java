package servicio.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.client.RestClient;

/** Pasos de los escenarios. Usan el programa completo, por HTTP. */
public class SuscripcionesSteps {

    private static final String RUTA = "/api/suscripciones";

    private Path carpeta;
    private Servicio servicio;
    private RestClient api;
    private ResponseEntity<String> respuesta;
    private List<ResponseEntity<String>> respuestas;
    private long id;

    @Given("un servicio sin suscripciones")
    public void servicioVacio() throws IOException {
        carpeta = Files.createTempDirectory("suscripciones");
        encender();
    }

    @After
    public void apagar() throws IOException {
        servicio.close();
        FileSystemUtils.deleteRecursively(carpeta);
    }

    @Given("que {string} tiene una suscripción activa")
    public void tieneUnaActiva(String email) {
        alta(email, "basico");
        aceptada(true);
        id = JsonPath.<Number>read(respuesta.getBody(), "$.suscripcion.id").longValue();
    }

    @Given("que {string} tiene una suscripción cancelada")
    public void tieneUnaCancelada(String email) {
        tieneUnaActiva(email);
        cancelarEsa();
        aceptada(true);
    }

    @Given("que no se pueden enviar avisos")
    public void avisosRotos() throws IOException {
        // En una carpeta no se puede escribir como si fuera un archivo.
        Files.deleteIfExists(Servicio.avisos(carpeta));
        Files.createDirectory(Servicio.avisos(carpeta));
    }

    @When("doy de alta a {string} con el plan {string}")
    public void alta(String email, String plan) {
        respuesta = pedirAlta(email, plan);
    }

    @When("cancelo esa suscripción")
    public void cancelarEsa() {
        cancelar(id);
    }

    @When("cancelo la suscripción {long}")
    public void cancelar(long una) {
        respuesta = pedirBaja(una);
    }

    @When("consulto esa suscripción")
    public void consultarEsa() {
        consultar(id);
    }

    @When("consulto la suscripción {long}")
    public void consultar(long una) {
        respuesta = api.get().uri(RUTA + "/" + una).retrieve().toEntity(String.class);
    }

    @When("apago y vuelvo a encender el servicio")
    public void reiniciar() {
        servicio.close();
        encender();
    }

    @When("{int} personas dan de alta a {string} a la vez")
    public void altasALaVez(int cuantas, String email) {
        aLaVez(cuantas, () -> pedirAlta(email, "basico"));
    }

    @When("{int} personas cancelan esa suscripción a la vez")
    public void bajasALaVez(int cuantas) {
        aLaVez(cuantas, () -> pedirBaja(id));
    }

    @Then("la acepta y dice que avisó")
    public void aceptaYAvisa() {
        aceptada(true);
    }

    @Then("la acepta y dice que no avisó")
    public void aceptaSinAvisar() {
        aceptada(false);
    }

    @Then("la suscripción de {string} tiene un número, el plan {string} y está {string} desde hoy")
    public void tieneLosDatos(String email, String plan, String estado) {
        Map<String, Object> ficha = ficha();
        assertTrue(((Number) ficha.get("id")).longValue() > 0);
        assertEquals(email, ficha.get("email"));
        assertEquals(plan, ficha.get("plan"));
        assertEquals(estado, ficha.get("estado"));
        assertEquals(LocalDate.now().toString(), ficha.get("alta"));
    }

    @Then("la suscripción está {string} desde hoy")
    public void estado(String estado) {
        consultarEsa();
        assertEquals(estado, ficha().get("estado"));
        assertEquals(LocalDate.now().toString(), ficha().get("baja"));
    }

    @Then("la rechaza con {string}")
    public void rechazada(String error) {
        assertTrue(List.of(400, 409).contains(codigo(respuesta)), respuesta.toString());
        assertEquals(error, detalle(respuesta));
    }

    @Then("la rechaza diciendo que ya estaba cancelada")
    public void yaCancelada() {
        assertEquals(409, codigo(respuesta));
        assertEquals(textoYaCancelada(), detalle(respuesta));
    }

    @Then("no la encuentra y responde {string}")
    public void noEncontrada(String error) {
        assertEquals(404, codigo(respuesta));
        assertEquals(error, detalle(respuesta));
    }

    @Then("se acepta {int} y se rechazan {int} con {string}")
    public void aceptadasYRechazadas(int aceptadas, int rechazadas, String error) {
        List<ResponseEntity<String>> conflictos =
                respuestas.stream().filter(una -> codigo(una) == 409).toList();
        assertEquals(aceptadas, exitos());
        assertEquals(rechazadas, conflictos.size());
        conflictos.forEach(una -> assertEquals(error, detalle(una)));
    }

    @Then("se acepta {int} y se rechazan {int} diciendo que ya estaba cancelada")
    public void unaBajaYLasDemasRechazadas(int aceptadas, int rechazadas) {
        aceptadasYRechazadas(aceptadas, rechazadas, textoYaCancelada());
    }

    @Then("{string} recibió {int} aviso(s)")
    public void recibio(String email, int cuantos) throws IOException {
        List<String> avisos = Files.readAllLines(Servicio.avisos(carpeta));
        assertEquals(cuantos, avisos.stream().filter(uno -> uno.startsWith(email)).count());
    }

    @Then("no se envió ningún aviso")
    public void sinAvisos() {
        assertTrue(Files.notExists(Servicio.avisos(carpeta)));
    }

    private void encender() {
        servicio = new Servicio(carpeta);
        api = servicio.cliente();
    }

    private ResponseEntity<String> pedirAlta(String email, String plan) {
        return api.post()
                .uri(RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "plan", plan))
                .retrieve()
                .toEntity(String.class);
    }

    private ResponseEntity<String> pedirBaja(long una) {
        String ruta = RUTA + "/" + una + "/cancelacion";
        return api.post().uri(ruta).retrieve().toEntity(String.class);
    }

    private void aLaVez(int cuantas, Supplier<ResponseEntity<String>> pedido) {
        respuestas = IntStream.range(0, cuantas).parallel().mapToObj(i -> pedido.get()).toList();
    }

    private void aceptada(boolean avisado) {
        assertTrue(respuesta.getStatusCode().is2xxSuccessful(), respuesta.toString());
        assertEquals(avisado, JsonPath.<Boolean>read(respuesta.getBody(), "$.avisado"));
    }

    private long exitos() {
        return respuestas.stream().filter(una -> una.getStatusCode().is2xxSuccessful()).count();
    }

    /** Los datos de la suscripción, que al crear y al cancelar vienen junto con el aviso. */
    private Map<String, Object> ficha() {
        Map<String, Object> cuerpo = JsonPath.read(respuesta.getBody(), "$");
        return cuerpo.containsKey("suscripcion")
                ? JsonPath.read(respuesta.getBody(), "$.suscripcion")
                : cuerpo;
    }

    private String textoYaCancelada() {
        return "La suscripción " + id + " ya estaba cancelada";
    }

    private static int codigo(ResponseEntity<String> una) {
        return una.getStatusCode().value();
    }

    private static String detalle(ResponseEntity<String> una) {
        return JsonPath.read(una.getBody(), "$.detail");
    }
}
