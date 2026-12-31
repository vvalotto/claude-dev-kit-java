package sitio;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Para los tests, siempre son las 09:30 del 2027-03-15. */
@TestConfiguration
public class RelojDePrueba {

    @Bean
    @Primary
    Clock relojFijo() {
        return Clock.fixed(Instant.parse("2027-03-15T09:30:00Z"), ZoneOffset.UTC);
    }
}
