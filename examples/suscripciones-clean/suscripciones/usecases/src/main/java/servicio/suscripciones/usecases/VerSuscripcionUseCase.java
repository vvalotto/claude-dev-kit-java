package servicio.suscripciones.usecases;

import java.time.LocalDate;
import servicio.suscripciones.usecases.ports.Suscripciones;

/** Consulta una suscripción. */
public class VerSuscripcionUseCase {

    private final Suscripciones suscripciones;

    /** Recibe dónde están guardadas. */
    public VerSuscripcionUseCase(Suscripciones suscripciones) {
        this.suscripciones = suscripciones;
    }

    /**
     * Los datos de una suscripción.
     *
     * @throws SuscripcionInexistente si no hay una con ese número
     */
    public Output ejecutar(Input pedido) {
        return suscripciones
                .buscar(pedido.id())
                .map(
                        una ->
                                new Output(
                                        pedido.id(),
                                        una.email().direccion(),
                                        una.plan().nombre(),
                                        una.alta(),
                                        una.baja()))
                .orElseThrow(() -> new SuscripcionInexistente(pedido.id()));
    }

    /** Cuál se consulta. */
    public record Input(long id) {}

    /** Sus datos. La {@code baja} es nula si está activa. */
    public record Output(long id, String email, String plan, LocalDate alta, LocalDate baja) {}
}
