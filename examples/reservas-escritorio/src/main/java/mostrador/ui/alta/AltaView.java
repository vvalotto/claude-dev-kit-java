package mostrador.ui.alta;

import java.util.Locale;
import java.util.function.Consumer;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** Dibuja el formulario y avisa qué hizo la persona. No decide nada. */
public final class AltaView {

    private static final int ESPACIO = 8;

    private final Label horario = new Label();
    private final TextField nombre = new TextField();
    private final Button confirmar = new Button();
    private final Label mensaje = new Label();
    private final VBox panel;

    /** Crea el panel. */
    public AltaView() {
        horario.setId("horario");
        horario.setWrapText(true);
        nombre.setId("nombre");
        confirmar.setId("confirmar");
        confirmar.setDefaultButton(true);
        mensaje.setId("mensaje");
        mensaje.setWrapText(true);
        Label titulo = new Label("Nueva reserva");
        titulo.getStyleClass().add("titulo");
        Label etiqueta = new Label("_Nombre");
        etiqueta.setMnemonicParsing(true);
        etiqueta.setLabelFor(nombre);
        panel = new VBox(ESPACIO, titulo, horario, etiqueta, nombre, confirmar, mensaje);
        panel.getStyleClass().add("panel");
    }

    /** Lo que se pone en la ventana. */
    public Parent panel() {
        return panel;
    }

    /**
     * Define qué se hace cuando cambia el nombre.
     *
     * @param accion recibe el texto completo
     */
    public void alEscribir(Consumer<String> accion) {
        nombre.textProperty().addListener((campo, antes, ahora) -> accion.accept(ahora));
    }

    /**
     * Define qué se hace al confirmar.
     *
     * @param accion lo que se hace
     */
    public void alConfirmar(Runnable accion) {
        confirmar.setOnAction(evento -> accion.run());
    }

    /**
     * Dibuja el panel.
     *
     * @param modelo todo lo que se muestra
     */
    public void mostrar(AltaModel modelo) {
        horario.setText(modelo.horario());
        if (!nombre.getText().equals(modelo.nombre())) {
            nombre.setText(modelo.nombre());
        }
        nombre.setEditable(!modelo.guardando());
        confirmar.setText(modelo.guardando() ? "Reservando…" : "_Reservar");
        confirmar.setDisable(!modelo.puedeConfirmar());
        mensaje.setText(modelo.mensaje());
        String estado = modelo.estado().name().toLowerCase(Locale.ROOT);
        mensaje.getStyleClass().setAll("label", estado);
    }
}
