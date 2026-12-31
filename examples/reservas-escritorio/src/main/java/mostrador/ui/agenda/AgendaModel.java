package mostrador.ui.agenda;

import java.time.LocalDate;
import java.util.List;
import mostrador.ui.events.Turno;

/**
 * Lo que muestra el panel de horarios.
 *
 * @param cancha la que se mira
 * @param dia el que se mira
 * @param franjas las horas del día; vacía si todavía no se buscaron o no se pudo
 * @param elegido el horario elegido, o {@link Turno#NINGUNO}
 * @param aviso qué está pasando; vacío si los horarios están al día
 */
public record AgendaModel(
        String cancha, LocalDate dia, List<Franja> franjas, Turno elegido, String aviso) {

    /** Guarda una copia de las franjas. */
    public AgendaModel {
        franjas = List.copyOf(franjas);
    }

    /** El panel de una cancha y un día, todavía sin horarios. */
    static AgendaModel vacio(String cancha, LocalDate dia) {
        return new AgendaModel(cancha, dia, List.of(), Turno.NINGUNO, "");
    }

    /** El mismo panel mientras se buscan los horarios. Los que había siguen a la vista. */
    AgendaModel buscando() {
        return new AgendaModel(cancha, dia, franjas, elegido, "Buscando los horarios…");
    }

    /** El mismo panel, con los horarios. Si el elegido ya no está libre, se suelta. */
    AgendaModel con(List<Franja> nuevas) {
        boolean sigue =
                nuevas.stream().anyMatch(franja -> franja.libre() && esElegida(franja));
        return new AgendaModel(cancha, dia, nuevas, sigue ? elegido : Turno.NINGUNO, "");
    }

    /** El mismo panel, sin horarios porque no se pudieron buscar. */
    AgendaModel fallido(String motivo) {
        return new AgendaModel(cancha, dia, List.of(), Turno.NINGUNO, motivo);
    }

    /** El mismo panel, con una franja elegida. */
    AgendaModel eligiendo(Franja franja) {
        return new AgendaModel(cancha, dia, franjas, turno(franja), aviso);
    }

    /** Dice si una franja es la elegida. */
    public boolean esElegida(Franja franja) {
        return elegido.equals(turno(franja));
    }

    private Turno turno(Franja franja) {
        return new Turno(cancha, dia, franja.desde(), franja.hasta());
    }
}
