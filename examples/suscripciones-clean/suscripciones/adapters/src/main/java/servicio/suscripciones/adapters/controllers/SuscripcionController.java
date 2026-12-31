package servicio.suscripciones.adapters.controllers;

import java.time.LocalDate;
import servicio.suscripciones.usecases.CancelarUseCase;
import servicio.suscripciones.usecases.DarDeAltaUseCase;
import servicio.suscripciones.usecases.VerSuscripcionUseCase;

/** Traduce los pedidos a los casos de uso y arma las respuestas. No conoce HTTP. */
public class SuscripcionController {

    private final DarDeAltaUseCase alta;
    private final CancelarUseCase cancelar;
    private final VerSuscripcionUseCase ver;

    /** Recibe los casos de uso. */
    public SuscripcionController(
            DarDeAltaUseCase alta, CancelarUseCase cancelar, VerSuscripcionUseCase ver) {
        this.alta = alta;
        this.cancelar = cancelar;
        this.ver = ver;
    }

    /** Da de alta una suscripción. */
    public Resultado crear(String email, String plan) {
        var creada = alta.ejecutar(new DarDeAltaUseCase.Input(email, plan));
        return new Resultado(
                ficha(creada.id(), creada.email(), creada.plan(), creada.alta(), null),
                creada.avisado());
    }

    /** Cancela una suscripción. */
    public Resultado cancelar(long id) {
        var baja = cancelar.ejecutar(new CancelarUseCase.Input(id));
        return new Resultado(
                ficha(id, baja.email(), baja.plan(), baja.alta(), baja.baja()), baja.avisado());
    }

    /** Muestra una suscripción. */
    public Ficha ver(long id) {
        var una = ver.ejecutar(new VerSuscripcionUseCase.Input(id));
        return ficha(id, una.email(), una.plan(), una.alta(), una.baja());
    }

    private static Ficha ficha(
            long id, String email, String plan, LocalDate alta, LocalDate baja) {
        return new Ficha(id, email, plan, baja == null ? "activa" : "cancelada", alta, baja);
    }

    /** Una suscripción, como se muestra. La {@code baja} es nula si está activa. */
    public record Ficha(
            long id, String email, String plan, String estado, LocalDate alta, LocalDate baja) {}

    /** Cómo quedó la suscripción y si se pudo avisar. */
    public record Resultado(Ficha suscripcion, boolean avisado) {}
}
