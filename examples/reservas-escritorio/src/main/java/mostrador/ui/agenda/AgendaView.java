package mostrador.ui.agenda;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Dibuja los horarios y avisa qué hizo la persona. No decide nada. */
public final class AgendaView {

    private static final int ESPACIO = 8;

    private final ComboBox<String> cancha = new ComboBox<>();
    private final DatePicker dia = new DatePicker();
    private final Button actualizar = new Button("Ac_tualizar");
    private final Label aviso = new Label();
    private final VBox horarios = new VBox(ESPACIO / 2.0);
    private final List<ToggleButton> botones = new ArrayList<>();
    private final VBox panel;
    private Consumer<Franja> alElegir = franja -> {};
    private boolean dibujando;

    /**
     * Crea el panel.
     *
     * @param canchas las que se pueden elegir
     */
    public AgendaView(List<String> canchas) {
        cancha.getItems().setAll(canchas);
        cancha.setId("cancha");
        dia.setId("dia");
        dia.setConverter(new Conversor());
        actualizar.setId("actualizar");
        aviso.setId("aviso-agenda");
        aviso.setWrapText(true);
        horarios.setId("horarios");
        ScrollPane lista = new ScrollPane(horarios);
        lista.setFitToWidth(true);
        lista.setFocusTraversable(false);
        VBox.setVgrow(lista, Priority.ALWAYS);
        HBox filtros =
                new HBox(
                        ESPACIO,
                        conNombre("_Cancha", cancha),
                        conNombre("_Día", dia),
                        actualizar);
        filtros.getStyleClass().add("filtros");
        panel = new VBox(ESPACIO, filtros, aviso, lista);
        panel.getStyleClass().add("panel");
    }

    /** Lo que se pone en la ventana. */
    public Parent panel() {
        return panel;
    }

    /**
     * Define qué se hace al cambiar de cancha o de día.
     *
     * @param accion recibe los dos datos
     */
    public void alVer(BiConsumer<String, LocalDate> accion) {
        Runnable avisar =
                () -> {
                    if (!dibujando) {
                        accion.accept(cancha.getValue(), dia.getValue());
                    }
                };
        cancha.setOnAction(evento -> avisar.run());
        dia.setOnAction(evento -> avisar.run());
    }

    /**
     * Define qué se hace al elegir un horario.
     *
     * @param accion recibe la franja
     */
    public void alElegir(Consumer<Franja> accion) {
        alElegir = accion;
    }

    /**
     * Define qué se hace al pedir los horarios de nuevo.
     *
     * @param accion lo que se hace
     */
    public void alActualizar(Runnable accion) {
        actualizar.setOnAction(evento -> accion.run());
    }

    /**
     * Dibuja el panel.
     *
     * @param modelo todo lo que se muestra
     */
    public void mostrar(AgendaModel modelo) {
        dibujando = true;
        cancha.setValue(modelo.cancha());
        dia.setValue(modelo.dia());
        aviso.setText(modelo.aviso());
        dibujarHorarios(modelo);
        dibujando = false;
    }

    /** Conserva los botones que ya están: si se cambiaran por otros, se perdería el foco. */
    private void dibujarHorarios(AgendaModel modelo) {
        int cantidad = modelo.franjas().size();
        while (botones.size() < cantidad) {
            botones.add(boton());
        }
        botones.subList(cantidad, botones.size()).clear();
        for (int hora = 0; hora < cantidad; hora++) {
            Franja franja = modelo.franjas().get(hora);
            ToggleButton boton = botones.get(hora);
            boton.setText(franja.texto());
            boton.setDisable(!franja.libre());
            boton.setSelected(modelo.esElegida(franja));
            boton.setOnAction(evento -> alElegir.accept(franja));
        }
        if (!horarios.getChildren().equals(botones)) {
            horarios.getChildren().setAll(botones);
        }
    }

    private static ToggleButton boton() {
        ToggleButton boton = new ToggleButton();
        boton.setMnemonicParsing(false);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.getStyleClass().add("horario");
        return boton;
    }

    private static VBox conNombre(String texto, Node campo) {
        Label nombre = new Label(texto);
        nombre.setMnemonicParsing(true);
        nombre.setLabelFor(campo);
        return new VBox(nombre, campo);
    }

    /** Si lo escrito no es una fecha, vuelve a la que estaba. */
    private final class Conversor extends StringConverter<LocalDate> {

        @Override
        public String toString(LocalDate fecha) {
            return FechaCorta.texto(fecha);
        }

        @Override
        public LocalDate fromString(String texto) {
            return FechaCorta.dia(texto, dia::getValue);
        }
    }
}
