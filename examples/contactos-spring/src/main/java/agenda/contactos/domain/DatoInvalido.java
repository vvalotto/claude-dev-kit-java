package agenda.contactos.domain;

/** Un dato de un contacto no es válido. El mensaje empieza con el nombre del dato. */
public class DatoInvalido extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Por ejemplo: dato {@code nombre}, motivo {@code no puede estar vacío}. */
    public DatoInvalido(String dato, String motivo) {
        super(dato + ": " + motivo);
    }
}
