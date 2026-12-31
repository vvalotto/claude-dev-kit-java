package mostrador.app;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeoutException;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import mostrador.ClubDePrueba;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;

/** Usa la ventana como una persona: mira, hace clic y escribe. No necesita pantalla. */
final class Mostrador {

    final ClubDePrueba club = new ClubDePrueba();
    private final FxRobot robot = new FxRobot();

    /** Abre la ventana y espera los horarios. */
    void abrir() throws TimeoutException {
        FxToolkit.registerPrimaryStage();
        FxToolkit.setupScene(
                () ->
                        new Ventana(
                                        club.api,
                                        ClubDePrueba.OFERTA,
                                        ClubDePrueba.RELOJ,
                                        club.tasks(Platform::runLater))
                                .escena());
        FxToolkit.showStage();
        esperar();
    }

    static void cerrar() throws TimeoutException {
        FxToolkit.hideStage();
    }

    /** Termina lo que esté en segundo plano y espera a que se vea. */
    void esperar() {
        for (int vuelta = 0; vuelta < 3; vuelta++) {
            club.terminarTareas();
            WaitForAsyncUtils.waitForFxEvents();
        }
    }

    void elegirCancha(String nombre) {
        robot.clickOn("#cancha").clickOn(nombre);
        esperar();
    }

    void escribirDia(String dia) {
        escribirDiaSinEsperar(dia);
        esperar();
    }

    void escribirDiaSinEsperar(String dia) {
        DatePicker campo = robot.lookup("#dia").queryAs(DatePicker.class);
        robot.clickOn(campo.getEditor());
        reemplazar(campo.getEditor(), dia);
        robot.type(KeyCode.ENTER);
        WaitForAsyncUtils.waitForFxEvents();
    }

    void elegirHora(String desde) {
        robot.clickOn(hora(desde));
        WaitForAsyncUtils.waitForFxEvents();
    }

    void escribirNombre(String nombre) {
        reemplazar(robot.lookup("#nombre").queryTextInputControl(), nombre);
    }

    void confirmar() {
        robot.clickOn("#confirmar");
        WaitForAsyncUtils.waitForFxEvents();
    }

    void actualizar() {
        robot.clickOn("#actualizar");
        esperar();
    }

    void tecla(KeyCode... teclas) {
        for (KeyCode tecla : teclas) {
            robot.type(tecla);
            WaitForAsyncUtils.waitForFxEvents();
        }
    }

    void escribir(String texto) {
        robot.write(texto);
        WaitForAsyncUtils.waitForFxEvents();
    }

    String foco() {
        Node nodo = robot.targetWindow().getScene().getFocusOwner();
        return nodo instanceof ToggleButton boton ? boton.getText() : nodo.getId();
    }

    List<String> horarios() {
        return botones().stream().map(ToggleButton::getText).toList();
    }

    ToggleButton hora(String desde) {
        return botones().stream()
                .filter(boton -> boton.getText().startsWith(desde))
                .findFirst()
                .orElseThrow();
    }

    String texto(String id) {
        return robot.lookup("#" + id).queryAs(Label.class).getText();
    }

    String nombre() {
        return robot.lookup("#nombre").queryTextInputControl().getText();
    }

    String dia() {
        return robot.lookup("#dia").queryAs(DatePicker.class).getEditor().getText();
    }

    Button botonConfirmar() {
        return robot.lookup("#confirmar").queryButton();
    }

    private Collection<ToggleButton> botones() {
        return robot.lookup(".horario").queryAllAs(ToggleButton.class);
    }

    private void reemplazar(TextInputControl campo, String texto) {
        robot.clickOn(campo).interact(campo::clear);
        escribir(texto);
    }
}
