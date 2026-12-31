package servicio.suscripciones.usecases;

import java.util.ArrayList;
import java.util.List;
import servicio.suscripciones.usecases.ports.AvisoNoEnviado;
import servicio.suscripciones.usecases.ports.Avisos;

/** Anota los avisos en una lista, o falla si se lo piden. */
class AvisosAnotados implements Avisos {

    final List<String> enviados = new ArrayList<>();
    boolean fallan;

    @Override
    public void alta(String email, String plan) {
        anotar("alta " + email + " " + plan);
    }

    @Override
    public void baja(String email) {
        anotar("baja " + email);
    }

    private void anotar(String aviso) {
        if (fallan) {
            throw new AvisoNoEnviado(null);
        }
        enviados.add(aviso);
    }
}
