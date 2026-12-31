package sitio.config;

import club.reservas.api.ReservasApi;
import club.reservas.application.command.CrearReservaHandler;
import club.reservas.application.query.VerAgendaHandler;
import club.reservas.application.query.VerReservaHandler;
import club.reservas.domain.agenda.Agendas;
import club.reservas.infrastructure.persistence.AgendasEnArchivo;
import club.reservas.infrastructure.persistence.AgendasPostgres;
import java.nio.file.Path;
import java.time.Clock;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Crea la entrada al módulo de reservas. */
@Configuration
public class ReservasConfig {

    /** La hora del club. */
    @Bean
    Clock reloj() {
        return Clock.systemDefaultZone();
    }

    /**
     * Elige dónde se guardan las reservas.
     *
     * @param base la dirección de la base de datos, o vacío para usar el archivo
     * @param archivo el archivo de las reservas
     * @return el repositorio
     */
    @Bean
    Agendas agendas(
            @Value("${club.base}") String base, @Value("${club.archivo}") Path archivo) {
        return base.isBlank() ? new AgendasEnArchivo(archivo) : new AgendasPostgres(base);
    }

    /**
     * Conecta los casos de uso.
     *
     * @param agendas dónde se guardan las reservas
     * @param reloj la hora del club
     * @return la entrada al módulo
     */
    @Bean
    ReservasApi reservas(Agendas agendas, Clock reloj) {
        return new ReservasApi(
                new CrearReservaHandler(agendas, () -> UUID.randomUUID().toString(), reloj),
                new VerReservaHandler(agendas),
                new VerAgendaHandler(agendas));
    }
}
