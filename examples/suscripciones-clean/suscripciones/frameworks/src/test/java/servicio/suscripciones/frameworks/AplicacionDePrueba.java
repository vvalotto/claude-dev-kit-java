package servicio.suscripciones.frameworks;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import servicio.suscripciones.adapters.controllers.SuscripcionController;
import servicio.suscripciones.usecases.CancelarUseCase;
import servicio.suscripciones.usecases.DarDeAltaUseCase;
import servicio.suscripciones.usecases.VerSuscripcionUseCase;
import servicio.suscripciones.usecases.ports.Avisos;
import servicio.suscripciones.usecases.ports.Suscripciones;

/** Arranca este módulo solo, con la hora fija y sin mandar avisos. */
@SpringBootApplication
public class AplicacionDePrueba {

    @Bean
    SuscripcionController controller(Suscripciones suscripciones) {
        Clock reloj = Clock.fixed(Instant.parse("2027-03-15T12:00:00Z"), ZoneOffset.UTC);
        Avisos avisos =
                new Avisos() {
                    @Override
                    public void alta(String email, String plan) {
                        // Se prueba en su módulo.
                    }

                    @Override
                    public void baja(String email) {
                        // Se prueba en su módulo.
                    }
                };
        return new SuscripcionController(
                new DarDeAltaUseCase(suscripciones, avisos, reloj),
                new CancelarUseCase(suscripciones, avisos, reloj),
                new VerSuscripcionUseCase(suscripciones));
    }
}
