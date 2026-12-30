package agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

/** Pasos de los escenarios. Usan la aplicación completa, por HTTP, en un puerto libre. */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class AgendaSteps {

    private static final String RUTA = "/api/contactos";

    private final RestClient api;
    private ResponseEntity<String> respuesta;
    private long id;

    public AgendaSteps(@LocalServerPort int puerto) {
        api =
                RestClient.builder()
                        .baseUrl("http://localhost:" + puerto)
                        // Un 404 es una respuesta más, no una falla del test.
                        .defaultStatusHandler(HttpStatusCode::isError, (pedido, error) -> {})
                        .build();
    }

    @Given("una agenda sin contactos")
    public void agendaVacia() {
        pedir(HttpMethod.GET, RUTA);
        List<Number> ids = leer("$[*].id");
        ids.forEach(uno -> pedir(HttpMethod.DELETE, RUTA + "/" + uno));
    }

    @Given("que existe el contacto {string}, {string}, {string}")
    public void existe(String nombre, String email, String telefono) {
        crear(nombre, email, telefono);
        responde(201);
        id = JsonPath.<Number>read(respuesta.getBody(), "$.id").longValue();
    }

    @When("creo el contacto {string}, {string}, {string}")
    public void crear(String nombre, String email, String telefono) {
        enviar(HttpMethod.POST, RUTA, nombre, email, telefono);
    }

    @When("pido todos los contactos")
    public void pedirTodos() {
        pedir(HttpMethod.GET, RUTA);
    }

    @When("pido ese contacto")
    public void pedirEse() {
        pedirUno(id);
    }

    @When("pido el contacto {long}")
    public void pedirUno(long uno) {
        pedir(HttpMethod.GET, RUTA + "/" + uno);
    }

    @When("reemplazo ese contacto por {string}, {string}, {string}")
    public void reemplazarEse(String nombre, String email, String telefono) {
        enviar(HttpMethod.PUT, RUTA + "/" + id, nombre, email, telefono);
    }

    @When("reemplazo el contacto {long}")
    public void reemplazarUno(long uno) {
        enviar(HttpMethod.PUT, RUTA + "/" + uno, "Ana", "ana@mail.com", "2");
    }

    @When("borro ese contacto")
    public void borrarEse() {
        borrarUno(id);
    }

    @When("borro el contacto {long}")
    public void borrarUno(long uno) {
        pedir(HttpMethod.DELETE, RUTA + "/" + uno);
    }

    @When("abro la página de Swagger")
    public void abrirSwagger() {
        pedir(HttpMethod.GET, "/swagger-ui.html");
        // La dirección corta lleva a la página, como lo hace el navegador.
        pedir(HttpMethod.GET, respuesta.getHeaders().getLocation().getPath());
    }

    @Then("responde {int}")
    public void responde(int codigo) {
        assertEquals(codigo, respuesta.getStatusCode().value(), respuesta.getBody());
    }

    @Then("la respuesta tiene los datos {string}, {string}, {string} y un id")
    public void tieneLosDatos(String nombre, String email, String telefono) {
        assertEquals(nombre, leer("$.nombre"));
        assertEquals(email, leer("$.email"));
        assertEquals(telefono, leer("$.telefono"));
        assertNotNull(leer("$.id"));
    }

    @Then("los nombres son {string}")
    public void losNombresSon(String nombres) {
        List<String> obtenidos = leer("$[*].nombre");
        assertEquals(nombres, String.join(", ", obtenidos));
    }

    @Then("el error nombra {string}")
    public void elErrorNombra(String dato) {
        String detalle = leer("$.detail");
        assertTrue(detalle.contains(dato), detalle);
    }

    @Then("la agenda sigue vacía")
    public void sigueVacia() {
        pedirTodos();
        assertEquals(List.of(), leer("$"));
    }

    @Then("están descriptas las operaciones {string} de {string}")
    public void estanDescriptas(String operaciones, String ruta) {
        pedir(HttpMethod.GET, "/v3/api-docs");
        Map<String, Object> descriptas = leer("$.paths['" + ruta + "']");
        assertEquals(operaciones, String.join(", ", new TreeSet<>(descriptas.keySet())));
    }

    private void pedir(HttpMethod metodo, String ruta) {
        respuesta = api.method(metodo).uri(ruta).retrieve().toEntity(String.class);
    }

    private void enviar(
            HttpMethod metodo, String ruta, String nombre, String email, String telefono) {
        respuesta =
                api.method(metodo)
                        .uri(ruta)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("nombre", nombre, "email", email, "telefono", telefono))
                        .retrieve()
                        .toEntity(String.class);
    }

    private <T> T leer(String ruta) {
        return JsonPath.read(respuesta.getBody(), ruta);
    }
}
