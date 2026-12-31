package mostrador.app;

import javafx.application.Application;

/** Punto de entrada. Está aparte porque Java no abre directamente una {@link Application}. */
public final class Main {

    private Main() {}

    /**
     * Abre la ventana.
     *
     * @param argumentos el archivo de las reservas; si falta, {@code reservas.txt}
     */
    public static void main(String[] argumentos) {
        Application.launch(MostradorApp.class, argumentos);
    }
}
