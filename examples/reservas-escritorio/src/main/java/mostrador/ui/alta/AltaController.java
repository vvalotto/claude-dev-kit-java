package mostrador.ui.alta;

import club.reservas.api.ReservasApi;
import club.reservas.api.ReservasApi.Alta;
import java.util.function.Consumer;
import mostrador.ui.events.ClubEvents;
import mostrador.ui.events.Turno;
import mostrador.ui.tasks.Tasks;

/** Hace las reservas y decide qué muestra el panel. No conoce la ventana. */
public final class AltaController {

    private final ReservasApi reservas;
    private final Tasks tasks;
    private final ClubEvents eventos;
    private final Consumer<AltaModel> mostrar;
    private AltaModel modelo = AltaModel.vacio();

    /**
     * Crea el controlador. Muestra algo recién con {@link #empezar}.
     *
     * @param reservas la entrada al negocio
     * @param tasks guarda sin trabar la ventana
     * @param eventos la comunicación con los otros paneles
     * @param mostrar recibe cada cambio
     */
    public AltaController(
            ReservasApi reservas, Tasks tasks, ClubEvents eventos, Consumer<AltaModel> mostrar) {
        this.reservas = reservas;
        this.tasks = tasks;
        this.eventos = eventos;
        this.mostrar = mostrar;
        eventos.alElegir(turno -> cambiar(modelo.con(turno)));
    }

    /** Muestra el panel vacío. */
    public void empezar() {
        cambiar(modelo);
    }

    /**
     * Guarda lo que se va escribiendo.
     *
     * @param nombre el texto completo
     */
    public void escribir(String nombre) {
        modelo = modelo.con(nombre);
    }

    /** Pide la reserva. Si falta elegir el horario o ya hay un pedido en curso, no pasa nada. */
    public void confirmar() {
        if (!modelo.puedeConfirmar()) {
            return;
        }
        Turno turno = modelo.turno();
        String nombre = modelo.nombre();
        cambiar(modelo.enviado());
        tasks.run(
                () -> pedir(turno, nombre),
                alta -> terminar(turno, alta),
                motivo -> {
                    cambiar(modelo.rechazado(motivo));
                    eventos.cambiar();
                });
    }

    private Alta pedir(Turno turno, String nombre) {
        return reservas.reservar(
                turno.cancha(),
                turno.dia().toString(),
                turno.desde().toString(),
                turno.hasta().toString(),
                nombre);
    }

    private void terminar(Turno turno, Alta alta) {
        String texto = alta.respuesta().texto();
        cambiar(
                alta.respuesta().aceptada()
                        ? modelo.confirmado(turno, texto)
                        : modelo.rechazado(texto));
        eventos.cambiar();
    }

    private void cambiar(AltaModel nuevo) {
        modelo = nuevo;
        mostrar.accept(nuevo);
    }
}
