package agenda.contactos.web;

import agenda.contactos.domain.Contacto;
import agenda.contactos.domain.ContactoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

/** La API con el servicio y la base reales, sin abrir un puerto. */
@SpringBootTest
@ActiveProfiles("test")
class ContactoControllerIT {

    private static final String RUTA = "/api/contactos";
    private static final String SOL =
            """
            {"nombre": "Ana Sol", "email": "sol@mail.com", "telefono": "3"}
            """;

    private final ContactoService servicio;
    private final RestTestClient api;
    private Contacto ana;

    @Autowired
    ContactoControllerIT(ContactoService servicio, WebApplicationContext aplicacion) {
        this.servicio = servicio;
        api = RestTestClient.bindToApplicationContext(aplicacion).build();
    }

    @BeforeEach
    void dejarSoloAAna() {
        servicio.todos().forEach(contacto -> servicio.borrar(contacto.id()));
        ana = servicio.guardar(new Contacto(null, "Ana Paz", "ana@mail.com", "2"));
    }

    @Test
    void creaYDevuelveLaDireccion() {
        var respuesta = pedir(HttpMethod.POST, RUTA, SOL).expectStatus().isCreated();

        long id = servicio.todos().getLast().id();
        respuesta.expectHeader().location(RUTA + "/" + id);
        respuesta.expectBody().json(json(id, "Ana Sol", "sol@mail.com", "3"));
    }

    @Test
    void muestraTodos() {
        api.get().uri(RUTA).exchange().expectStatus().isOk()
                .expectBody()
                .json("[" + json(ana.id(), "Ana Paz", "ana@mail.com", "2") + "]");
    }

    @Test
    void muestraUno() {
        api.get().uri(ruta(ana.id())).exchange().expectStatus().isOk()
                .expectBody()
                .json(json(ana.id(), "Ana Paz", "ana@mail.com", "2"));
    }

    @Test
    void reemplaza() {
        pedir(HttpMethod.PUT, ruta(ana.id()), SOL).expectStatus().isOk()
                .expectBody()
                .json(json(ana.id(), "Ana Sol", "sol@mail.com", "3"));
    }

    @Test
    void borra() {
        api.delete().uri(ruta(ana.id())).exchange().expectStatus().isNoContent()
                .expectBody()
                .isEmpty();
        assertError(api.get().uri(ruta(ana.id())).exchange(), 404);
    }

    @Test
    void unIdInexistenteEs404() {
        long id = ana.id() + 1;

        assertError(api.get().uri(ruta(id)).exchange(), 404)
                .jsonPath("$.detail")
                .isEqualTo("No existe el contacto " + id);
    }

    @Test
    void unDatoInvalidoEs400() {
        assertError(pedir(HttpMethod.POST, RUTA, "{\"nombre\": \"Ana\"}"), 400)
                .jsonPath("$.detail")
                .isEqualTo("email: no puede estar vacío");
    }

    @Test
    void unEmailRepetidoEs409() {
        String repetido = SOL.replace("sol@", "ANA@");

        assertError(pedir(HttpMethod.POST, RUTA, repetido), 409)
                .jsonPath("$.detail")
                .isEqualTo("Ya existe un contacto con el email ana@mail.com");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{mal", "[]"})
    void unCuerpoIlegibleEs400(String cuerpo) {
        assertError(pedir(HttpMethod.POST, RUTA, cuerpo), 400);
    }

    @Test
    void unIdQueNoEsUnNumeroEs400() {
        assertError(api.get().uri(RUTA + "/abc").exchange(), 400);
    }

    private RestTestClient.ResponseSpec pedir(HttpMethod metodo, String ruta, String cuerpo) {
        return api.method(metodo)
                .uri(ruta)
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo)
                .exchange();
    }

    private static RestTestClient.BodyContentSpec assertError(
            RestTestClient.ResponseSpec respuesta, int codigo) {
        respuesta.expectStatus().isEqualTo(codigo);
        respuesta.expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON);
        return respuesta.expectBody();
    }

    private static String ruta(long id) {
        return RUTA + "/" + id;
    }

    private static String json(long id, String nombre, String email, String telefono) {
        return """
                {"id": %d, "nombre": "%s", "email": "%s", "telefono": "%s"}
                """
                .formatted(id, nombre, email, telefono);
    }
}
