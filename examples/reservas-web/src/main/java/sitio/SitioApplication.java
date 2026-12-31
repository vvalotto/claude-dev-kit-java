package sitio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Punto de entrada: arranca el servidor. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class SitioApplication {

    /**
     * Arranca la aplicación.
     *
     * @param args opciones de Spring
     */
    public static void main(String[] args) {
        SpringApplication.run(SitioApplication.class, args);
    }
}
