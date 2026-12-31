package mostrador.ui.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tarea T1. Casos: docs/plans/US-001-test-design.md. */
class TasksTest {

    private final List<Runnable> fondo = new ArrayList<>();
    private final List<Runnable> pantalla = new ArrayList<>();
    private final List<String> resultados = new ArrayList<>();
    private final Tasks tasks = new Tasks(fondo::add, pantalla::add);

    @Test
    void trabajaEnElFondoYEntregaEnLaPantalla() {
        tasks.run(() -> anotar("trabajo"), resultados::add, motivo -> anotar("fallo"));
        assertEquals(List.of(), resultados);
        fondo.getFirst().run();
        assertEquals(List.of("trabajo"), resultados);
        pantalla.getFirst().run();
        assertEquals(List.of("trabajo", "listo"), resultados);
    }

    @Test
    void unErrorTambienSeEntregaEnLaPantalla() {
        tasks.run(
                () -> {
                    throw new IllegalStateException("sin disco");
                },
                valor -> anotar("listo"),
                resultados::add);
        fondo.getFirst().run();
        assertEquals(List.of(), resultados);
        pantalla.getFirst().run();
        assertEquals(List.of("sin disco"), resultados);
    }

    @Test
    void unErrorSinTextoIgualDiceQuePaso() {
        tasks.run(
                () -> {
                    throw new IllegalStateException();
                },
                valor -> anotar("listo"),
                resultados::add);
        fondo.getFirst().run();
        pantalla.getFirst().run();
        assertEquals(List.of("java.lang.IllegalStateException"), resultados);
    }

    private String anotar(String texto) {
        resultados.add(texto);
        return "listo";
    }
}
