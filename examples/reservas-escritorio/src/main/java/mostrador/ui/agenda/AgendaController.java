package mostrador.ui.agenda;

import club.reservas.api.ReservasApi;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mostrador.ui.events.ClubEvents;
import mostrador.ui.events.Turno;
import mostrador.ui.tasks.Tasks;

/** Decide qué muestra el panel de horarios. No conoce la ventana. */
public final class AgendaController {

    private final ReservasApi reservas;
    private final Oferta oferta;
    private final Clock reloj;
    private final Tasks tasks;
    private final ClubEvents eventos;
    private final Consumer<AgendaModel> mostrar;
    private AgendaModel modelo;
    private int pedidos;

    /**
     * Crea el controlador. Muestra algo recién con {@link #empezar}.
     *
     * @param reservas la entrada al negocio
     * @param oferta las canchas y el horario del club
     * @param reloj la hora del club
     * @param tasks hace las consultas sin trabar la ventana
     * @param eventos la comunicación con los otros paneles
     * @param mostrar recibe cada cambio
     */
    public AgendaController(
            ReservasApi reservas,
            Oferta oferta,
            Clock reloj,
            Tasks tasks,
            ClubEvents eventos,
            Consumer<AgendaModel> mostrar) {
        this.reservas = reservas;
        this.oferta = oferta;
        this.reloj = reloj;
        this.tasks = tasks;
        this.eventos = eventos;
        this.mostrar = mostrar;
        this.modelo = AgendaModel.vacio(oferta.canchas().getFirst(), LocalDate.now(reloj));
        eventos.alCambiar(this::empezar);
    }

    /** Busca los horarios de la cancha y el día que se están mirando. */
    public void empezar() {
        cambiar(modelo.buscando());
        pedidos++;
        int pedido = pedidos;
        String cancha = modelo.cancha();
        LocalDate dia = modelo.dia();
        tasks.run(
                () -> reservas.agenda(cancha, dia.toString()),
                respuesta -> terminar(pedido, () -> modelo(respuesta)),
                motivo -> terminar(pedido, () -> modelo.fallido(motivo)));
    }

    /**
     * Cambia de cancha o de día.
     *
     * @param cancha la nueva
     * @param dia el nuevo
     */
    public void ver(String cancha, LocalDate dia) {
        eventos.elegir(Turno.NINGUNO);
        modelo = AgendaModel.vacio(cancha, dia);
        empezar();
    }

    /**
     * Elige un horario.
     *
     * @param franja una libre; si no lo está, no pasa nada
     */
    public void elegir(Franja franja) {
        if (franja.libre()) {
            cambiar(modelo.eligiendo(franja));
            eventos.elegir(modelo.elegido());
        }
    }

    private AgendaModel modelo(ReservasApi.Dia respuesta) {
        if (!respuesta.respuesta().aceptada()) {
            return modelo.fallido(respuesta.respuesta().texto());
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        return modelo.con(oferta.franjas(modelo.dia(), respuesta.ocupados(), ahora));
    }

    /** Una respuesta que llega tarde, cuando ya se pidió otra cosa, no se muestra. */
    private void terminar(int pedido, Supplier<AgendaModel> resultado) {
        if (pedido != pedidos) {
            return;
        }
        Turno anterior = modelo.elegido();
        cambiar(resultado.get());
        if (!modelo.elegido().equals(anterior)) {
            eventos.elegir(modelo.elegido());
        }
    }

    private void cambiar(AgendaModel nuevo) {
        modelo = nuevo;
        mostrar.accept(nuevo);
    }
}
