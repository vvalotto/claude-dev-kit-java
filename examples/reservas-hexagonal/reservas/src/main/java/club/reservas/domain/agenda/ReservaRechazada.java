package club.reservas.domain.agenda;

/** Una regla del negocio impide hacer la reserva. El mensaje explica el motivo. */
public final class ReservaRechazada extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param motivo por qué se rechaza, para mostrar al usuario
     */
    public ReservaRechazada(String motivo) {
        super(motivo);
    }
}
