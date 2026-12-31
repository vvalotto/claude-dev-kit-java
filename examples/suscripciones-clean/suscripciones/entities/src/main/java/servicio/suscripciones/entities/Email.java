package servicio.suscripciones.entities;

import java.util.Locale;
import java.util.regex.Pattern;

/** Una dirección de email, en minúsculas y sin espacios en los extremos. */
public record Email(String direccion) {

    private static final Pattern FORMA = Pattern.compile("[^\\s@]+@[^\\s@]+");

    /**
     * Valida y normaliza la dirección.
     *
     * @throws DatoInvalido si no tiene la forma {@code usuario@dominio}
     */
    public Email {
        direccion = direccion == null ? "" : direccion.strip().toLowerCase(Locale.ROOT);
        if (!FORMA.matcher(direccion).matches()) {
            throw new DatoInvalido("email", "debe tener la forma usuario@dominio");
        }
    }
}
