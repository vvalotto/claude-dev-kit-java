package servicio.suscripciones.usecases.ports;

import java.util.Optional;
import servicio.suscripciones.entities.Suscripcion;

/** Dónde se guardan las suscripciones. */
public interface Suscripciones {

    /**
     * Guarda una nueva.
     *
     * @return la misma, con su número
     * @throws EmailConSuscripcion si el email ya tiene una activa, también si otro programa la
     *     guardó un instante antes
     */
    Suscripcion agregar(Suscripcion nueva);

    /** La suscripción con ese número, si existe. */
    Optional<Suscripcion> buscar(long id);

    /**
     * Guarda la baja de una suscripción que ya estaba.
     *
     * @throws servicio.suscripciones.entities.SuscripcionYaCancelada si otro programa la canceló
     *     antes; esa baja no cambia
     */
    void guardarBaja(Suscripcion cancelada);
}
