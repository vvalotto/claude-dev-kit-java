package servicio.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada: arranca el servidor. Busca las piezas y las tablas de todos los contextos. */
@SpringBootApplication(scanBasePackages = "servicio")
@AutoConfigurationPackage(basePackages = "servicio")
public class ServicioApplication {

    /**
     * Arranca la aplicación.
     *
     * @param args opciones de Spring
     */
    public static void main(String[] args) {
        SpringApplication.run(ServicioApplication.class, args);
    }
}
