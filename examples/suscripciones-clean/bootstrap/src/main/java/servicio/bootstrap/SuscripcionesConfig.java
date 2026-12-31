package servicio.bootstrap;

import java.nio.file.Path;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import servicio.suscripciones.adapters.controllers.SuscripcionController;
import servicio.suscripciones.adapters.gateways.AvisosEnArchivo;
import servicio.suscripciones.usecases.CancelarUseCase;
import servicio.suscripciones.usecases.DarDeAltaUseCase;
import servicio.suscripciones.usecases.VerSuscripcionUseCase;
import servicio.suscripciones.usecases.ports.Avisos;
import servicio.suscripciones.usecases.ports.Suscripciones;

/** Conecta las suscripciones: qué guarda, qué avisa y quién usa cada cosa. */
@Configuration
class SuscripcionesConfig {

    @Bean
    Avisos avisos(@Value("${servicio.avisos}") Path archivo) {
        return new AvisosEnArchivo(archivo);
    }

    @Bean
    SuscripcionController suscripcionController(Suscripciones suscripciones, Avisos avisos) {
        Clock reloj = Clock.systemDefaultZone();
        return new SuscripcionController(
                new DarDeAltaUseCase(suscripciones, avisos, reloj),
                new CancelarUseCase(suscripciones, avisos, reloj),
                new VerSuscripcionUseCase(suscripciones));
    }
}
