package mostrador.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javafx.application.Application;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;

/** Tarea T7: la aplicación completa, con su archivo. Casos: docs/plans/US-001-test-design.md. */
class MostradorAppIT {

    @TempDir private Path carpeta;
    private Application aplicacion;

    @AfterEach
    void cerrar() throws TimeoutException {
        if (aplicacion != null) {
            FxToolkit.cleanupApplication(aplicacion);
        }
    }

    @Test
    void usaElArchivoQueSeLeIndica() throws Exception {
        Path archivo = carpeta.resolve("club.txt");
        LocalDate dia = LocalDate.now().plusDays(1);
        Ajustes.reservas("", archivo, Clock.systemDefaultZone())
                .reservar("cancha-1", dia.toString(), "10:00", "11:00", "Ana Paz");
        FxToolkit.registerPrimaryStage();
        aplicacion = FxToolkit.setupApplication(MostradorApp.class, archivo.toString());
        FxRobot robot = new FxRobot();
        robot.interact(
                () ->
                        robot.lookup("#dia")
                                .queryAs(DatePicker.class)
                                .setValue(dia));
        String esperado = "10:00 a 11:00 · Ocupado · ANA-1, Ana Paz";
        WaitForAsyncUtils.waitFor(
                10, TimeUnit.SECONDS, () -> textos(robot).contains(esperado));
        assertEquals(14, textos(robot).size());
        assertTrue(Files.exists(archivo));
    }

    @Test
    void leeLasCanchasYElHorarioDelClub() {
        assertEquals(List.of("cancha-1", "cancha-2", "cancha-3"), Ajustes.oferta().canchas());
        assertEquals(8, Ajustes.oferta().abre());
        assertEquals(22, Ajustes.oferta().cierra());
    }

    private static List<String> textos(FxRobot robot) {
        return robot.lookup(".horario").queryAllAs(ToggleButton.class).stream()
                .map(ToggleButton::getText)
                .toList();
    }
}
