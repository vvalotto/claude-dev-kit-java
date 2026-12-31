package servicio.suscripciones.usecases;

/** No hay una suscripción con el número pedido. */
public class SuscripcionInexistente extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** El mensaje nombra el número. */
    public SuscripcionInexistente(long id) {
        super("No existe la suscripción " + id);
    }
}
