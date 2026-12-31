package sitio.reservas.web;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.api.ReservasApi;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.htmlunit.Page;
import org.htmlunit.WebClient;
import org.htmlunit.WebResponse;
import org.htmlunit.html.HtmlButton;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;
import sitio.RelojDePrueba;

/** Usa el sitio completo, con el módulo de reservas real y un archivo de prueba. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(RelojDePrueba.class)
class ReservasControllerIT {

    private static final String DIA = "2027-03-15";
    private static final String NUEVA =
            "/reservas/nueva?recurso=cancha-1&fecha=2027-03-15&desde=10:00&hasta=11:00";

    @LocalServerPort private int puerto;

    @Value("${club.archivo}")
    private Path archivo;

    @Autowired private ReservasApi reservas;

    private final WebClient navegador = new WebClient();

    @BeforeEach
    void preparar() throws IOException {
        Files.deleteIfExists(archivo);
        navegador.getOptions().setThrowExceptionOnFailingStatusCode(false);
    }

    @AfterEach
    void cerrar() {
        navegador.close();
    }

    @Test
    void sinDatosMuestraLaPrimeraCanchaYHoy() throws IOException {
        HtmlPage pagina = abrir("/");

        assertEquals(200, codigo(pagina));
        assertEquals("cancha-1, " + DIA, pagina.querySelector("h2").getTextContent());
        assertEquals(4, pagina.querySelectorAll(".horas > li").size());
    }

    @Test
    void unaHoraOcupadaNoSeOfreceYDiceQuienReservo() throws IOException {
        reservas.reservar("cancha-1", DIA, "10:00", "11:00", "Beto");

        HtmlPage pagina = abrir("/?recurso=cancha-1&fecha=" + DIA);

        String hora = hora(pagina, "10:00").asNormalizedText();
        assertTrue(hora.contains("Ocupado"), hora);
        assertTrue(hora.contains("BETO-1 Beto"), hora);
        assertEquals(
                1, pagina.querySelectorAll(".horas a[aria-label^='Reservar']").size());
        assertEquals(1, pagina.querySelectorAll(".reservas li").size());
    }

    @Test
    void cadaCodigoLlevaASuReserva() throws IOException {
        reservas.reservar("cancha-1", DIA, "10:00", "10:30", "Ana");
        reservas.reservar("cancha-1", DIA, "10:30", "11:00", "Beto");
        HtmlPage pagina = abrir("/?recurso=cancha-1&fecha=" + DIA);

        for (String numero : List.of("ANA-1", "BETO-1")) {
            HtmlPage reserva = pagina.getAnchorByText(numero).click();

            assertEquals(200, codigo(reserva));
            assertEquals(numero, reserva.querySelector(".numero").getTextContent());
        }
    }

    @Test
    void unaHoraPasadaMuestraSuReservaYNoSeOfrece() throws IOException {
        reservas.reservar("cancha-1", DIA, "09:30", "10:00", "Ana");

        HtmlElement hora = hora(abrir("/?recurso=cancha-1&fecha=" + DIA), "09:00");

        assertEquals("Ya pasó", hora.querySelector(".estado").getTextContent());
        assertEquals("ANA-1", hora.querySelector(".reservas a").getTextContent());
        assertNull(hora.querySelector("a[aria-label^='Reservar']"));
    }

    @Test
    void unNombreConHtmlSeVeEscritoEnLaLista() throws IOException {
        reservas.reservar("cancha-1", DIA, "10:00", "11:00", "Eva <b>Paz</b>");

        HtmlElement hora = hora(abrir("/?recurso=cancha-1&fecha=" + DIA), "10:00");

        assertEquals("Eva <b>Paz</b>", hora.querySelector(".nombre").getTextContent());
        assertNull(hora.querySelector("b"));
    }

    @ParameterizedTest
    @CsvSource({
        "/?recurso=cancha-9, El club no tiene «cancha-9»",
        "/?fecha=15/3, La fecha «15/3» no es válida: se escribe como 2027-03-15",
    })
    void unDatoInvalidoEs400SinHorarios(String ruta, String motivo) throws IOException {
        HtmlPage pagina = abrir(ruta);

        assertAll(
                () -> assertEquals(400, codigo(pagina)),
                () -> assertEquals(motivo, error(pagina)),
                () -> assertEquals(0, pagina.querySelectorAll(".horas > li").size()));
    }

    @Test
    void reservarRedirigeALaReservaYRecargarNoLaRepite() throws IOException {
        HtmlForm formulario = formulario(NUEVA);
        formulario.getInputByName("nombre").setValue("Ana Paz");

        HtmlPage reserva = enviar(formulario);
        HtmlPage recargada = (HtmlPage) reserva.refresh();

        String numero = reserva.querySelector(".numero").getTextContent();
        assertTrue(reserva.getUrl().getPath().endsWith("/reservas/" + numero));
        assertEquals("Reserva confirmada", reserva.querySelector("h1").getTextContent());
        assertEquals("Reserva", recargada.querySelector("h1").getTextContent());
        assertEquals(1, reservas.agenda("cancha-1", DIA).ocupados().size());
    }

    @ParameterizedTest
    @CsvSource({
        "nombre, '  ', Falta el nombre de quien reserva",
        "hasta, 09:00, El horario 10:00 a 09:00 no termina después de empezar",
        "desde, '', La hora «» no es válida: se escribe como 10:00",
        "fecha, 2027-03-14, El horario 10:00 a 11:00 del 2027-03-14 ya pasó",
    })
    void unRechazoEs422YConservaLoEscrito(String campo, String valor, String motivo)
            throws IOException {
        HtmlForm formulario = formulario(NUEVA);
        formulario.getInputByName("nombre").setValue("Ana Paz");
        formulario.getInputByName(campo).setValue(valor);

        HtmlPage pagina = enviar(formulario);

        HtmlForm otraVez = pagina.querySelector("form");
        assertEquals(422, codigo(pagina));
        assertEquals(motivo, error(pagina));
        for (String nombre : List.of("fecha", "desde", "hasta", "nombre")) {
            assertEquals(
                    formulario.getInputByName(nombre).getValue(),
                    otraVez.getInputByName(nombre).getValue());
        }
    }

    @Test
    void unaCanchaQueElClubNoTieneNoSeReserva() throws IOException {
        HtmlForm formulario = formulario(NUEVA);
        formulario.getInputByName("nombre").setValue("Ana Paz");
        formulario.getSelectByName("recurso").getOption(0).setValueAttribute("cancha-9");

        HtmlPage pagina = enviar(formulario);

        assertEquals(422, codigo(pagina));
        assertEquals("El club no tiene «cancha-9»", error(pagina));
        assertTrue(reservas.agenda("cancha-9", DIA).ocupados().isEmpty());
    }

    @Test
    void sinDatosElFormularioEstaVacio() throws IOException {
        assertEquals("", formulario("/reservas/nueva").getInputByName("nombre").getValue());
    }

    @Test
    void unFormularioDeOtroSitioSeRechaza() {
        ResponseEntity<String> respuesta =
                RestClient.create("http://localhost:" + puerto)
                        .post()
                        .uri("/reservas")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .accept(MediaType.TEXT_HTML)
                        .body(
                                "recurso=cancha-1&fecha=2027-03-15"
                                        + "&desde=10:00&hasta=11:00&nombre=Eva")
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, (pedido, error) -> {})
                        .toEntity(String.class);

        assertEquals(403, respuesta.getStatusCode().value());
        assertTrue(respuesta.getBody().contains("No se pudo atender el pedido"));
        assertTrue(reservas.agenda("cancha-1", DIA).ocupados().isEmpty());
    }

    @Test
    void consultaPorNumeroYLimpiaLosEspacios() throws IOException {
        String numero = reservas.reservar("cancha-2", DIA, "10:00", "11:00", "Beto").numero();
        HtmlForm formulario = formulario("/reservas");
        formulario.getInputByName("numero").setValue(" " + numero + " ");

        HtmlPage pagina = enviar(formulario);

        assertEquals(
                "cancha-2, 2027-03-15, 10:00 a 11:00, a nombre de Beto",
                pagina.querySelector(".dato").getTextContent());
    }

    @ParameterizedTest
    @CsvSource({"no-existe", "?x=1&y", "ñandú 100%", "a/b"})
    void unNumeroInexistenteEs404YSeConserva(String numero) throws IOException {
        HtmlForm formulario = formulario("/reservas");
        formulario.getInputByName("numero").setValue(numero);

        HtmlPage pagina = enviar(formulario);

        assertEquals(404, codigo(pagina));
        assertEquals("No existe la reserva " + numero, error(pagina));
        HtmlForm otraVez = pagina.querySelector("form");
        assertEquals(numero, otraVez.getInputByName("numero").getValue());
    }

    @Test
    void unaDireccionDesconocidaTieneSuPagina() throws IOException {
        HtmlPage pagina = abrir("/otra-cosa");

        assertEquals(404, codigo(pagina));
        assertEquals("Esa página no existe", pagina.querySelector("h1").getTextContent());
    }

    @Test
    void siFallaElArchivoLaPaginaNoMuestraDetalles() throws IOException {
        Files.createDirectory(archivo);
        try {
            HtmlPage pagina = abrir("/");

            assertEquals(500, codigo(pagina));
            assertEquals(
                    "Algo falló de nuestro lado", pagina.querySelector("h1").getTextContent());
            assertFalse(contenido(pagina).contains(archivo.getFileName().toString()));
        } finally {
            Files.delete(archivo);
        }
    }

    @Test
    void elNavegadorSoloCargaArchivosDelSitio() throws IOException {
        WebResponse respuesta = abrir("/").getWebResponse();

        assertTrue(
                respuesta
                        .getResponseHeaderValue("Content-Security-Policy")
                        .contains("default-src 'self'"));
        Page estilos = navegador.getPage("http://localhost:" + puerto + "/css/estilos.css");
        assertEquals(200, estilos.getWebResponse().getStatusCode());
    }

    private HtmlPage abrir(String ruta) throws IOException {
        return navegador.getPage("http://localhost:" + puerto + ruta);
    }

    private HtmlForm formulario(String ruta) throws IOException {
        return abrir(ruta).querySelector("form");
    }

    private static HtmlPage enviar(HtmlForm formulario) throws IOException {
        // Sin las ayudas del navegador (required, type="date"): se prueba lo que decide el sitio.
        formulario.setAttribute("novalidate", "novalidate");
        return formulario.<HtmlButton>querySelector("button").click();
    }

    private static HtmlElement hora(HtmlPage pagina, String desde) {
        return pagina.querySelectorAll(".horas > li").stream()
                .map(HtmlElement.class::cast)
                .filter(hora -> hora.asNormalizedText().startsWith(desde))
                .findFirst()
                .orElseThrow();
    }

    private static int codigo(HtmlPage pagina) {
        return pagina.getWebResponse().getStatusCode();
    }

    private static String contenido(HtmlPage pagina) {
        return pagina.getWebResponse().getContentAsString();
    }

    private static String error(HtmlPage pagina) {
        return pagina.querySelector("[role=alert]").getTextContent();
    }
}
