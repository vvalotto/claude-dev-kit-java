package servicio.suscripciones.frameworks.persistence;

import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import servicio.suscripciones.entities.Suscripcion;
import servicio.suscripciones.entities.SuscripcionYaCancelada;
import servicio.suscripciones.usecases.ports.EmailConSuscripcion;
import servicio.suscripciones.usecases.ports.Suscripciones;

/** Guarda las suscripciones en la base de datos. */
@Repository
class SuscripcionesJpa implements Suscripciones {

    private final SuscripcionJpaRepository filas;

    SuscripcionesJpa(SuscripcionJpaRepository filas) {
        this.filas = filas;
    }

    @Override
    public Suscripcion agregar(Suscripcion nueva) {
        try {
            return filas.saveAndFlush(new SuscripcionModel(nueva)).aSuscripcion();
        } catch (DataIntegrityViolationException error) {
            // La única restricción que una Suscripcion válida puede violar es la del email.
            throw new EmailConSuscripcion(nueva.email().direccion());
        }
    }

    @Override
    public Optional<Suscripcion> buscar(long id) {
        return filas.findById(id).map(SuscripcionModel::aSuscripcion);
    }

    @Override
    @Transactional
    public void guardarBaja(Suscripcion cancelada) {
        if (filas.cancelar(cancelada.id(), cancelada.baja()) == 0) {
            throw new SuscripcionYaCancelada(cancelada.id());
        }
    }
}
