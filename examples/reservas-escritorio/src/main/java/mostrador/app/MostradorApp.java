package mostrador.app;

import club.reservas.api.ReservasApi;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import mostrador.ui.tasks.Tasks;

/** La aplicación: abre la ventana y, al cerrarla, termina lo que se está guardando. */
public final class MostradorApp extends Application {

    private static final String ARCHIVO = "reservas.txt";

    private final ExecutorService fondo = Executors.newSingleThreadExecutor();

    /** Constructor que usa JavaFX. */
    public MostradorApp() {
        // No hay nada que preparar antes de abrir la ventana.
    }

    @Override
    public void start(Stage ventana) {
        List<String> argumentos = getParameters().getUnnamed();
        Path archivo = Path.of(argumentos.isEmpty() ? ARCHIVO : argumentos.getFirst());
        Clock reloj = Clock.systemDefaultZone();
        String base = System.getenv().getOrDefault("CLUB_DB", "");
        ReservasApi reservas = Ajustes.reservas(base, archivo, reloj);
        Tasks tasks = new Tasks(fondo, Platform::runLater);
        ventana.setTitle("Mostrador del club");
        ventana.setScene(new Ventana(reservas, Ajustes.oferta(), reloj, tasks).escena());
        ventana.show();
    }

    @Override
    public void stop() {
        fondo.shutdown();
    }
}
