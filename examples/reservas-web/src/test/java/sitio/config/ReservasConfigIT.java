package sitio.config;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.infrastructure.persistence.AgendasEnArchivo;
import club.reservas.infrastructure.persistence.AgendasPostgres;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ReservasConfigIT {

    private static final Path ARCHIVO = Path.of("target", "reservas-de-prueba.txt");

    private final ReservasConfig config = new ReservasConfig();

    @Test
    void sinBaseUsaElArchivo() {
        assertInstanceOf(AgendasEnArchivo.class, config.agendas("", ARCHIVO));
    }

    @Test
    void conUnaBaseUsaPostgres() {
        // Todavía no se conecta: AgendasPostgres lo hace al usarse.
        assertInstanceOf(
                AgendasPostgres.class,
                config.agendas("jdbc:postgresql://localhost/club", ARCHIVO));
    }

    @Test
    void elRelojDaLaHoraActual() {
        Duration diferencia = Duration.between(config.reloj().instant(), Instant.now());

        assertTrue(diferencia.abs().compareTo(Duration.ofMinutes(1)) < 0);
    }
}
