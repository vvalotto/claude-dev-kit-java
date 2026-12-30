package club.reservas.infrastructure.persistence;

/** La base de datos falló. El mensaje no incluye la dirección, que puede tener una contraseña. */
public final class BaseNoDisponible extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param causa el error original
     */
    public BaseNoDisponible(Throwable causa) {
        super("No se pudo usar la base de datos de reservas", causa);
    }
}
