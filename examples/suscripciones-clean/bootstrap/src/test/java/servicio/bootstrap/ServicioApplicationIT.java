package servicio.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;

/** El programa completo: arranque, conexiones y configuración. */
class ServicioApplicationIT {

    @TempDir private Path carpeta;

    @Test
    void conectaLaApiConLaBaseYLosAvisos() throws IOException {
        try (Servicio servicio = new Servicio(carpeta)) {
            String creada =
                    servicio.cliente()
                            .post()
                            .uri("/api/suscripciones")
                            .contentType(MediaType.APPLICATION_JSON)
                            .body("{\"email\": \"ana@mail.com\", \"plan\": \"basico\"}")
                            .retrieve()
                            .body(String.class);

            assertTrue(creada.contains("\"avisado\":true"), creada);
        }
        assertTrue(Files.exists(carpeta.resolve("base.mv.db")));
        assertEquals(
                List.of("ana@mail.com: tu suscripción basico está activa"),
                Files.readAllLines(Servicio.avisos(carpeta)));
    }

    @Test
    void swaggerMuestraLasOperaciones() {
        try (Servicio servicio = new Servicio(carpeta)) {
            String pagina = leer(servicio, "/swagger-ui/index.html");
            String api = leer(servicio, "/v3/api-docs");

            assertTrue(pagina.contains("swagger-ui"), pagina);
            assertTrue(api.contains("Da de alta una suscripción"), api);
            assertTrue(api.contains("Cancela una suscripción"), api);
            assertTrue(api.contains("Muestra una suscripción"), api);
        }
    }

    private static String leer(Servicio servicio, String ruta) {
        return servicio.cliente().get().uri(ruta).retrieve().body(String.class);
    }
}
