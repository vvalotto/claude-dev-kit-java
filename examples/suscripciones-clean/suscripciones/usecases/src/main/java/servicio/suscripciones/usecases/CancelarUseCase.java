package servicio.suscripciones.usecases;

import java.time.Clock;
import java.time.LocalDate;
import servicio.suscripciones.entities.Suscripcion;
import servicio.suscripciones.usecases.ports.AvisoNoEnviado;
import servicio.suscripciones.usecases.ports.Avisos;
import servicio.suscripciones.usecases.ports.Suscripciones;

/** Da de baja una suscripción y avisa. */
public class CancelarUseCase {

    private final Suscripciones suscripciones;
    private final Avisos avisos;
    private final Clock reloj;

    /** Recibe dónde guardar, cómo avisar y la hora. */
    public CancelarUseCase(Suscripciones suscripciones, Avisos avisos, Clock reloj) {
        this.suscripciones = suscripciones;
        this.avisos = avisos;
        this.reloj = reloj;
    }

    /**
     * Cancela desde hoy. Si el aviso falla, la baja queda igual.
     *
     * @throws SuscripcionInexistente si no hay una con ese número
     * @throws servicio.suscripciones.entities.SuscripcionYaCancelada si ya estaba cancelada
     */
    public Output ejecutar(Input pedido) {
        Suscripcion suscripcion =
                suscripciones
                        .buscar(pedido.id())
                        .orElseThrow(() -> new SuscripcionInexistente(pedido.id()));
        suscripcion.cancelar(LocalDate.now(reloj));
        suscripciones.guardarBaja(suscripcion);
        String email = suscripcion.email().direccion();
        return new Output(
                pedido.id(),
                email,
                suscripcion.plan().nombre(),
                suscripcion.alta(),
                suscripcion.baja(),
                avisar(email));
    }

    private boolean avisar(String email) {
        try {
            avisos.baja(email);
            return true;
        } catch (AvisoNoEnviado error) {
            return false;
        }
    }

    /** Cuál se cancela. */
    public record Input(long id) {}

    /** La suscripción cancelada y si se pudo avisar. */
    public record Output(
            long id,
            String email,
            String plan,
            LocalDate alta,
            LocalDate baja,
            boolean avisado) {}
}
