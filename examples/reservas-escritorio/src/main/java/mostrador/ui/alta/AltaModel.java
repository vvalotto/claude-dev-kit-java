package mostrador.ui.alta;

import java.time.format.DateTimeFormatter;
import mostrador.ui.events.Turno;

/**
 * Lo que muestra el panel para reservar.
 *
 * @param turno el horario elegido, o {@link Turno#NINGUNO}
 * @param nombre lo que se escribió
 * @param estado en qué está el pedido
 * @param mensaje el resultado del último pedido; vacío si no hay ninguno
 */
public record AltaModel(Turno turno, String nombre, Estado estado, String mensaje) {

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    /** El panel al abrir la ventana. */
    static AltaModel vacio() {
        return new AltaModel(Turno.NINGUNO, "", Estado.LISTO, "");
    }

    /** Dice si hay un horario elegido y no se está guardando otro pedido. */
    public boolean puedeConfirmar() {
        return !turno.equals(Turno.NINGUNO) && !guardando();
    }

    /** Dice si se está guardando un pedido. */
    public boolean guardando() {
        return estado == Estado.GUARDANDO;
    }

    /** El horario elegido, como se muestra. */
    public String horario() {
        return turno.equals(Turno.NINGUNO)
                ? "Elegí un horario libre de la lista"
                : "%s, %s, de %s a %s"
                        .formatted(
                                turno.cancha(),
                                DIA.format(turno.dia()),
                                turno.desde(),
                                turno.hasta());
    }

    /** Con otro horario. Si se elige uno, el resultado anterior deja de mostrarse. */
    AltaModel con(Turno otro) {
        boolean borrar = !otro.equals(Turno.NINGUNO) && !guardando();
        return new AltaModel(
                otro, nombre, borrar ? Estado.LISTO : estado, borrar ? "" : mensaje);
    }

    /** Con otro nombre. */
    AltaModel con(String otro) {
        return new AltaModel(turno, otro, estado, mensaje);
    }

    /** Mientras se guarda. */
    AltaModel enviado() {
        return new AltaModel(turno, nombre, Estado.GUARDANDO, "");
    }

    /** Con la reserva hecha. Si mientras tanto se eligió otro horario, se conserva. */
    AltaModel confirmado(Turno hecho, String texto) {
        Turno queda = turno.equals(hecho) ? Turno.NINGUNO : turno;
        return new AltaModel(queda, "", Estado.CONFIRMADO, texto);
    }

    /** Con el motivo por el que no se hizo. Conserva el nombre. */
    AltaModel rechazado(String motivo) {
        return new AltaModel(turno, nombre, Estado.RECHAZADO, motivo);
    }

    /** Situación del pedido. */
    public enum Estado {
        /** Se puede completar. */
        LISTO,
        /** Se está guardando. */
        GUARDANDO,
        /** Se hizo la reserva. */
        CONFIRMADO,
        /** No se hizo la reserva. */
        RECHAZADO
    }
}
