package club.reservas.domain.agenda;

/** Otra reserva ya tiene ese número: hay que elegir uno nuevo. */
public final class CodigoRepetido extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param numero el repetido
     */
    public CodigoRepetido(String numero) {
        super("Ya hay una reserva con el número " + numero);
    }
}
