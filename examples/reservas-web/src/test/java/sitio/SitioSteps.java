package sitio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.api.ReservasApi;
import club.reservas.api.ReservasApi.Alta;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.htmlunit.WebClient;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.HtmlAnchor;
import org.htmlunit.html.HtmlButton;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlPage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Pasos de los escenarios. Usan el sitio como una persona, con un navegador sin pantalla. */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(RelojDePrueba.class)
public class SitioSteps {

    private final String sitio;
    private final Path archivo;
    private final Clock reloj;
    private final ReservasApi negocio;
    private final WebClient navegador = new WebClient();
    private HtmlPage pagina;
    private String numero;

    public SitioSteps(
            @LocalServerPort int puerto,
            @Value("${club.archivo}") Path archivo,
            Clock reloj,
            ReservasApi negocio) {
        this.sitio = "http://localhost:" + puerto;
        this.archivo = archivo;
        this.reloj = reloj;
        this.negocio = negocio;
        // Un 404 es una página más, no una falla del test.
        navegador.getOptions().setThrowExceptionOnFailingStatusCode(false);
    }

    @After
    public void cerrar() {
        navegador.close();
    }

    @Given("un club con cancha-1 y cancha-2, abierto de 8 a 12, sin reservas")
    public void clubSinReservas() throws IOException {
        // Las canchas y el horario están en application-test.properties.
        Files.deleteIfExists(archivo);
    }

    @Given("que son las {string} del {string}")
    public void queSonLas(String hora, String fecha) {
        assertEquals(fecha + "T" + hora, LocalDateTime.now(reloj).toString());
    }

    @Given("que {string} está reservada el {string} de {string} a {string}")
    public void reservada(String recurso, String fecha, String desde, String hasta) {
        reservadaPor("Beto", recurso, fecha, desde, hasta);
    }

    @Given("que {string} reservó {string} el {string} de {string} a {string}")
    public void reservadaPor(
            String nombre, String recurso, String fecha, String desde, String hasta) {
        Alta alta = negocio.reservar(recurso, fecha, desde, hasta, nombre);
        assertTrue(alta.respuesta().aceptada(), alta.respuesta().texto());
        numero = alta.numero();
    }

    @When("otra persona reserva {string} el {string} de {string} a {string}")
    public void otraPersonaReserva(String recurso, String fecha, String desde, String hasta) {
        reservada(recurso, fecha, desde, hasta);
    }

    @When("abro la página de inicio")
    public void abrirInicio() throws IOException {
        abrir("/");
    }

    @When("abro la dirección {string}")
    public void abrir(String direccion) throws IOException {
        pagina = navegador.getPage(sitio + direccion);
    }

    @When("elijo {string} y el día {string}")
    public void elegir(String recurso, String fecha) throws IOException {
        abrirInicio();
        HtmlForm formulario = formulario();
        formulario.getSelectByName("recurso").setSelectedAttribute(recurso, true);
        formulario.getInputByName("fecha").setValue(fecha);
        enviar("Ver horarios");
    }

    @When("elijo reservar a las {string}")
    public void elegirHora(String hora) throws IOException {
        pagina =
                pagina.<HtmlAnchor>querySelector("a[aria-label='Reservar a las " + hora + "']")
                        .click();
    }

    @When("toco el código {string}")
    public void tocarCodigo(String codigo) throws IOException {
        pagina = pagina.getAnchorByText(codigo).click();
    }

    @When("completo el nombre {string} y confirmo")
    public void confirmar(String nombre) throws IOException {
        formulario().getInputByName("nombre").setValue(nombre);
        enviar("Confirmar la reserva");
    }

    @When("consulto esa reserva por su número")
    public void consultarEsa() throws IOException {
        consultar(numero);
    }

    @When("consulto la reserva {string}")
    public void consultar(String cual) throws IOException {
        abrirInicio();
        pagina = pagina.getAnchorByText("Consultar una reserva").click();
        formulario().getInputByName("numero").setValue(cual);
        enviar("Buscar");
    }

    @Then("veo los horarios de {string} del {string}")
    public void veoLosHorarios(String recurso, String fecha) {
        assertEquals(recurso + ", " + fecha, texto("h2"));
    }

    @Then("las horas se ven así:")
    public void lasHoras(DataTable esperadas) {
        List<List<String>> horas =
                pagina.querySelectorAll(".horas > li").stream()
                        .map(
                                hora ->
                                        List.of(
                                                texto(hora, ".hora"),
                                                texto(hora, ".estado")))
                        .toList();
        assertEquals(esperadas.asLists(), horas);
    }

    @Then("cada hora muestra sus reservas:")
    public void lasReservas(DataTable esperadas) {
        List<List<String>> horas =
                pagina.querySelectorAll(".horas > li").stream()
                        .map(
                                hora ->
                                        // Cucumber lee una celda vacía como null.
                                        Arrays.asList(
                                                texto(hora, ".hora"),
                                                texto(hora, ".estado"),
                                                reservas(hora)))
                        .toList();
        assertEquals(esperadas.rows(1).asLists(), horas);
    }

    private static String reservas(DomNode hora) {
        String todas =
                hora.querySelectorAll(".reservas li").stream()
                        .map(una -> una.getTextContent().strip().replaceAll("\\s+", " "))
                        .collect(Collectors.joining(", "));
        return todas.isEmpty() ? null : todas;
    }

    @Then("veo la reserva {string} con su número")
    public void veoLaReserva(String datos) {
        assertEquals(datos, texto(".dato"));
        String visto = texto(".numero");
        assertTrue(negocio.ver(visto).aceptada(), "No es el número de una reserva: " + visto);
    }

    @Then("a las {string} del {string} {string} se ve {string}")
    public void aLasSeVe(String hora, String fecha, String recurso, String estado)
            throws IOException {
        abrir("/?recurso=" + recurso + "&fecha=" + fecha);
        DomNode fila =
                pagina.querySelectorAll(".horas > li").stream()
                        .filter(una -> texto(una, ".hora").startsWith(hora))
                        .findFirst()
                        .orElseThrow();
        assertEquals(estado, texto(fila, ".estado"));
    }

    @Then("veo el error {string}")
    public void veoElError(String motivo) {
        assertEquals(motivo, texto("[role=alert]"));
    }

    @Then("el formulario conserva {string}, {string}, {string}, {string} y {string}")
    public void conserva(
            String recurso, String fecha, String desde, String hasta, String nombre) {
        HtmlForm formulario = formulario();
        assertEquals(
                recurso,
                formulario.getSelectByName("recurso").getSelectedOptions().get(0).getText());
        assertEquals(fecha, formulario.getInputByName("fecha").getValue());
        assertEquals(desde, formulario.getInputByName("desde").getValue());
        assertEquals(hasta, formulario.getInputByName("hasta").getValue());
        assertEquals(nombre, formulario.getInputByName("nombre").getValue());
    }

    private HtmlForm formulario() {
        return pagina.querySelector("main form");
    }

    private void enviar(String boton) throws IOException {
        HtmlButton encontrado = formulario().querySelector("button");
        assertEquals(boton, encontrado.getTextContent());
        pagina = encontrado.click();
    }

    private String texto(String selector) {
        return texto(pagina, selector);
    }

    private static String texto(DomNode donde, String selector) {
        return donde.querySelector(selector).getTextContent();
    }
}
