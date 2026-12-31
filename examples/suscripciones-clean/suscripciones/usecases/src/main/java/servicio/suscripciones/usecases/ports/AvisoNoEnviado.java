package servicio.suscripciones.usecases.ports;

/** El aviso no salió. */
public class AvisoNoEnviado extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Conserva el error original. */
    public AvisoNoEnviado(Throwable causa) {
        super("No se pudo enviar el aviso", causa);
    }
}
