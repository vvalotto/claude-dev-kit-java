package agenda.contactos.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Una persona de la agenda. Guarda los textos sin espacios en los extremos y el email en
 * minúsculas. El {@code id} es nulo mientras no se guardó.
 */
public record Contacto(Long id, String nombre, String email, String telefono) {

    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+");

    /**
     * Valida y normaliza los datos.
     *
     * @throws DatoInvalido si el nombre o el teléfono está vacío, o el email no tiene la forma
     *     {@code usuario@dominio}
     */
    public Contacto {
        nombre = conTexto("nombre", nombre);
        email = conTexto("email", email).toLowerCase(Locale.ROOT);
        telefono = conTexto("teléfono", telefono);
        if (!EMAIL.matcher(email).matches()) {
            throw new DatoInvalido("email", "debe tener la forma usuario@dominio");
        }
    }

    private static String conTexto(String dato, String valor) {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalido(dato, "no puede estar vacío");
        }
        return valor.strip();
    }
}
