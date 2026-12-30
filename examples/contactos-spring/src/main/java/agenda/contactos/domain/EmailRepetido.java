package agenda.contactos.domain;

/** Otro contacto ya tiene ese email. */
public class EmailRepetido extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** El mensaje nombra el email. */
    public EmailRepetido(String email) {
        super("Ya existe un contacto con el email " + email);
    }
}
