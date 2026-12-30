package csvtool;

/** Problema que se le explica al usuario. */
public final class ErrorCsv extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param mensaje qué pasó y con qué dato
     */
    public ErrorCsv(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea el error a partir de otro.
     *
     * @param mensaje qué pasó y con qué dato
     * @param causa error original
     */
    public ErrorCsv(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
