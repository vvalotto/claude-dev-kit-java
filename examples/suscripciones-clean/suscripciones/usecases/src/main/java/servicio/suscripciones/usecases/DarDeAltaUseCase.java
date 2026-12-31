package servicio.suscripciones.usecases;

import java.time.Clock;
import java.time.LocalDate;
import servicio.suscripciones.entities.Email;
import servicio.suscripciones.entities.Plan;
import servicio.suscripciones.entities.Suscripcion;
import servicio.suscripciones.usecases.ports.AvisoNoEnviado;
import servicio.suscripciones.usecases.ports.Avisos;
import servicio.suscripciones.usecases.ports.Suscripciones;

/** Da de alta una suscripción y avisa. */
public class DarDeAltaUseCase {

    private final Suscripciones suscripciones;
    private final Avisos avisos;
    private final Clock reloj;

    /** Recibe dónde guardar, cómo avisar y la hora. */
    public DarDeAltaUseCase(Suscripciones suscripciones, Avisos avisos, Clock reloj) {
        this.suscripciones = suscripciones;
        this.avisos = avisos;
        this.reloj = reloj;
    }

    /**
     * Crea la suscripción desde hoy. Si el aviso falla, la suscripción queda igual.
     *
     * @throws servicio.suscripciones.entities.DatoInvalido si el email o el plan no es válido
     * @throws servicio.suscripciones.usecases.ports.EmailConSuscripcion si ya tiene una activa
     */
    public Output ejecutar(Input pedido) {
        Suscripcion nueva =
                Suscripcion.nueva(
                        new Email(pedido.email()), Plan.de(pedido.plan()), LocalDate.now(reloj));
        Suscripcion creada = suscripciones.agregar(nueva);
        String email = creada.email().direccion();
        String plan = creada.plan().nombre();
        return new Output(creada.id(), email, plan, creada.alta(), avisar(email, plan));
    }

    private boolean avisar(String email, String plan) {
        try {
            avisos.alta(email, plan);
            return true;
        } catch (AvisoNoEnviado error) {
            return false;
        }
    }

    /** A quién y con qué plan. */
    public record Input(String email, String plan) {}

    /** La suscripción creada y si se pudo avisar. */
    public record Output(long id, String email, String plan, LocalDate alta, boolean avisado) {}
}
