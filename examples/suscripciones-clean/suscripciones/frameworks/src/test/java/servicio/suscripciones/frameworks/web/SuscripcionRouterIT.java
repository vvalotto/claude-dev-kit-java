package servicio.suscripciones.frameworks.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;
import servicio.suscripciones.adapters.controllers.SuscripcionController;

/** La API con los casos de uso y la base reales, sin abrir un puerto. */
@SpringBootTest
class SuscripcionRouterIT {

    private static final String RUTA = "/api/suscripciones";

    private final SuscripcionController controller;
    private final RestTestClient api;

    @Autowired
    SuscripcionRouterIT(SuscripcionController controller, WebApplicationContext aplicacion) {
        this.controller = controller;
        api = RestTestClient.bindToApplicationContext(aplicacion).build();
    }

    @Test
    void daDeAltaYDevuelveLaDireccion() {
        var respuesta = pedirAlta("{\"email\": \"alta@mail.com\", \"plan\": \"premium\"}");

        respuesta.expectStatus().isCreated();
        respuesta.expectHeader().valueMatches("Location", RUTA + "/[0-9]+");
        respuesta
                .expectBody()
                .json(
                        """
                        {"avisado": true, "suscripcion": {"email": "alta@mail.com",
                         "plan": "premium", "estado": "activa", "alta": "2027-03-15",
                         "baja": null}}""");
    }

    @Test
    void muestraYCancela() {
        long id = controller.crear("baja@mail.com", "basico").suscripcion().id();

        api.get().uri(RUTA + "/" + id).exchange().expectStatus().isOk()
                .expectBody().jsonPath("$.estado").isEqualTo("activa");
        cancelar(id).expectStatus().isOk()
                .expectBody().jsonPath("$.suscripcion.baja").isEqualTo("2027-03-15");
        assertError(cancelar(id), 409, "La suscripción " + id + " ya estaba cancelada");
    }

    @Test
    void unaQueNoExisteEs404() {
        String detalle = "No existe la suscripción 999";

        assertError(api.get().uri(RUTA + "/999").exchange(), 404, detalle);
        assertError(cancelar(999), 404, detalle);
    }

    @Test
    void unEmailConSuscripcionEs409() {
        controller.crear("ana@mail.com", "basico");

        assertError(
                pedirAlta("{\"email\": \"ANA@mail.com\", \"plan\": \"premium\"}"),
                409,
                "ana@mail.com ya tiene una suscripción activa");
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                "{} | email: debe tener la forma usuario@dominio",
                "{\"email\": \"a@b.com\"} | plan: debe ser basico o premium",
            })
    void unDatoInvalidoEs400(String cuerpo, String detalle) {
        assertError(pedirAlta(cuerpo), 400, detalle);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{mal", "[]"})
    void unCuerpoIlegibleEs400(String cuerpo) {
        pedirAlta(cuerpo).expectStatus().isBadRequest();
    }

    @Test
    void unNumeroIlegibleEs400() {
        api.get().uri(RUTA + "/ana").exchange().expectStatus().isBadRequest();
    }

    private RestTestClient.ResponseSpec pedirAlta(String cuerpo) {
        return api.post().uri(RUTA).contentType(MediaType.APPLICATION_JSON).body(cuerpo)
                .exchange();
    }

    private RestTestClient.ResponseSpec cancelar(long id) {
        return api.post().uri(RUTA + "/" + id + "/cancelacion").exchange();
    }

    private static void assertError(
            RestTestClient.ResponseSpec respuesta, int codigo, String detalle) {
        respuesta.expectStatus().isEqualTo(codigo)
                .expectBody().jsonPath("$.detail").isEqualTo(detalle);
    }
}
