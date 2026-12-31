package servicio.suscripciones.usecases.ports;

/** Cómo se avisa a los suscriptores. */
public interface Avisos {

    /**
     * Avisa que la suscripción está activa.
     *
     * @throws AvisoNoEnviado si no se pudo
     */
    void alta(String email, String plan);

    /**
     * Avisa que la suscripción se canceló.
     *
     * @throws AvisoNoEnviado si no se pudo
     */
    void baja(String email);
}
