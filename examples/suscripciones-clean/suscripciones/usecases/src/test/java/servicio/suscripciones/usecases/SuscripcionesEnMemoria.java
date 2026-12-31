package servicio.suscripciones.usecases;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import servicio.suscripciones.entities.Suscripcion;
import servicio.suscripciones.entities.SuscripcionYaCancelada;
import servicio.suscripciones.usecases.ports.EmailConSuscripcion;
import servicio.suscripciones.usecases.ports.Suscripciones;

/** Cumple el contrato del puerto sin una base de datos. */
class SuscripcionesEnMemoria implements Suscripciones {

    private final Map<Long, Suscripcion> filas = new HashMap<>();

    @Override
    public Suscripcion agregar(Suscripcion nueva) {
        boolean repetida =
                filas.values().stream()
                        .anyMatch(una -> una.baja() == null && una.email().equals(nueva.email()));
        if (repetida) {
            throw new EmailConSuscripcion(nueva.email().direccion());
        }
        filas.put(filas.size() + 1L, conId(filas.size() + 1L, nueva));
        return buscar(filas.size()).orElseThrow();
    }

    @Override
    public Optional<Suscripcion> buscar(long id) {
        return Optional.ofNullable(filas.get(id)).map(una -> conId(id, una));
    }

    @Override
    public void guardarBaja(Suscripcion cancelada) {
        if (filas.get(cancelada.id()).baja() != null) {
            throw new SuscripcionYaCancelada(cancelada.id());
        }
        filas.put(cancelada.id(), conId(cancelada.id(), cancelada));
    }

    int cantidad() {
        return filas.size();
    }

    /** Una copia: cambiar la que se entregó no cambia la guardada. */
    private static Suscripcion conId(long id, Suscripcion una) {
        return new Suscripcion(id, una.email(), una.plan(), una.alta(), una.baja());
    }
}
