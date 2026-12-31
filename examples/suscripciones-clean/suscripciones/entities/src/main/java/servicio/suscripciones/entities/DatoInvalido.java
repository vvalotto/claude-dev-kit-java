package servicio.suscripciones.entities;

/** Un dato de una suscripción no es válido. El mensaje empieza con el nombre del dato. */
public class DatoInvalido extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Por ejemplo: dato {@code plan}, motivo {@code debe ser basico o premium}. */
    public DatoInvalido(String dato, String motivo) {
        super(dato + ": " + motivo);
    }
}
