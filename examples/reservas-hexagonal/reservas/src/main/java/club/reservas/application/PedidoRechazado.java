package club.reservas.application;

/** El contexto no puede cumplir un pedido. El mensaje explica el motivo al usuario. */
public final class PedidoRechazado extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param motivo por qué se rechaza
     */
    public PedidoRechazado(String motivo) {
        super(motivo);
    }

    /**
     * Crea el error a partir de otro.
     *
     * @param motivo por qué se rechaza
     * @param causa el error original
     */
    public PedidoRechazado(String motivo, RuntimeException causa) {
        super(motivo, causa);
    }
}
