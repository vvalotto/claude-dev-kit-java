package mostrador.ui.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Comunica a los paneles sin que se conozcan entre sí. */
public final class ClubEvents {

    private final List<Consumer<Turno>> alElegir = new ArrayList<>();
    private final List<Runnable> alCambiar = new ArrayList<>();

    /** Crea el canal, sin nadie que escuche. */
    public ClubEvents() {
        // Las listas empiezan vacías.
    }

    /**
     * Escucha qué horario se eligió.
     *
     * @param accion recibe el horario, o {@link Turno#NINGUNO} si dejó de haber uno
     */
    public void alElegir(Consumer<Turno> accion) {
        alElegir.add(accion);
    }

    /**
     * Escucha si las reservas pueden haber cambiado.
     *
     * @param accion lo que se hace
     */
    public void alCambiar(Runnable accion) {
        alCambiar.add(accion);
    }

    /**
     * Avisa qué horario se eligió.
     *
     * @param turno el horario, o {@link Turno#NINGUNO}
     */
    public void elegir(Turno turno) {
        alElegir.forEach(accion -> accion.accept(turno));
    }

    /** Avisa que las reservas pueden haber cambiado. */
    public void cambiar() {
        alCambiar.forEach(Runnable::run);
    }
}
