package servicio.suscripciones.entities;

/** La suscripción ya tenía una baja. */
public class SuscripcionYaCancelada extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** El mensaje nombra el número. */
    public SuscripcionYaCancelada(long id) {
        super("La suscripción " + id + " ya estaba cancelada");
    }
}
