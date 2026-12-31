package servicio.bootstrap;

import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

/** El programa completo, encendido en un puerto libre y con los datos en una carpeta. */
final class Servicio implements AutoCloseable {

    private final ConfigurableApplicationContext programa;

    Servicio(Path carpeta) {
        programa =
                SpringApplication.run(
                        ServicioApplication.class,
                        "--server.port=0",
                        "--spring.main.banner-mode=off",
                        "--spring.datasource.url=jdbc:h2:file:" + carpeta.resolve("base"),
                        "--servicio.avisos=" + avisos(carpeta));
    }

    static Path avisos(Path carpeta) {
        return carpeta.resolve("avisos.txt");
    }

    RestClient cliente() {
        String puerto = programa.getEnvironment().getProperty("local.server.port");
        return RestClient.builder()
                .baseUrl("http://localhost:" + puerto)
                // Un 404 es una respuesta más, no una falla del test.
                .defaultStatusHandler(HttpStatusCode::isError, (pedido, error) -> {})
                .build();
    }

    @Override
    public void close() {
        programa.close();
    }
}
