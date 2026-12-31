package servicio.suscripciones.usecases.ports;

/** Ese email ya tiene una suscripción activa. */
public class EmailConSuscripcion extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** El mensaje nombra el email. */
    public EmailConSuscripcion(String email) {
        super(email + " ya tiene una suscripción activa");
    }
}
