package agenda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada: arranca el servidor. */
@SpringBootApplication
public class AgendaApplication {

    /**
     * Arranca la aplicación.
     *
     * @param args opciones de Spring
     */
    public static void main(String[] args) {
        SpringApplication.run(AgendaApplication.class, args);
    }
}
