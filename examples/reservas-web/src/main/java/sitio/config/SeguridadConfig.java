package sitio.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/** Deja entrar sin usuario. Conserva la protección de los formularios (CSRF) de Spring. */
@Configuration
public class SeguridadConfig {

    private static final String POLITICA =
            "default-src 'self'; form-action 'self'; base-uri 'none'";

    /**
     * Define quién entra y qué puede cargar el navegador: solo archivos de este sitio.
     *
     * @param http la configuración de Spring Security
     * @return las reglas
     */
    @Bean
    SecurityFilterChain seguridad(HttpSecurity http) {
        return http.authorizeHttpRequests(pedidos -> pedidos.anyRequest().permitAll())
                .headers(h -> h.contentSecurityPolicy(csp -> csp.policyDirectives(POLITICA)))
                .build();
    }
}
