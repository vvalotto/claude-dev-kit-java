package mostrador.app;

import club.reservas.api.ReservasApi;
import java.time.Clock;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import mostrador.ui.agenda.AgendaController;
import mostrador.ui.agenda.AgendaView;
import mostrador.ui.agenda.Oferta;
import mostrador.ui.alta.AltaController;
import mostrador.ui.alta.AltaView;
import mostrador.ui.events.ClubEvents;
import mostrador.ui.tasks.Tasks;

/** Crea los paneles y conecta cada vista con su controlador. */
final class Ventana {

    private static final int ANCHO = 820;
    private static final int ALTO = 640;
    private static final double DIVISION = 0.6;

    private final ReservasApi reservas;
    private final Oferta oferta;
    private final Clock reloj;
    private final Tasks tasks;
    private final ClubEvents eventos = new ClubEvents();

    Ventana(ReservasApi reservas, Oferta oferta, Clock reloj, Tasks tasks) {
        this.reservas = reservas;
        this.oferta = oferta;
        this.reloj = reloj;
        this.tasks = tasks;
    }

    Scene escena() {
        SplitPane division = new SplitPane(agenda(), alta());
        division.setDividerPositions(DIVISION);
        Scene escena = new Scene(division, ANCHO, ALTO);
        escena.getStylesheets()
                .add(Ventana.class.getResource("mostrador.css").toExternalForm());
        return escena;
    }

    private Parent agenda() {
        AgendaView vista = new AgendaView(oferta.canchas());
        AgendaController controlador =
                new AgendaController(reservas, oferta, reloj, tasks, eventos, vista::mostrar);
        vista.alVer(controlador::ver);
        vista.alElegir(controlador::elegir);
        vista.alActualizar(controlador::empezar);
        controlador.empezar();
        return vista.panel();
    }

    private Parent alta() {
        AltaView vista = new AltaView();
        AltaController controlador =
                new AltaController(reservas, tasks, eventos, vista::mostrar);
        vista.alEscribir(controlador::escribir);
        vista.alConfirmar(controlador::confirmar);
        controlador.empezar();
        return vista.panel();
    }
}
