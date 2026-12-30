package agenda.contactos.domain;

/** No hay un contacto con el id pedido. */
public class ContactoInexistente extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** El mensaje nombra el id. */
    public ContactoInexistente(long id) {
        super("No existe el contacto " + id);
    }
}
