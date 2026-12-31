package mostrador.ui.tasks;

import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Hace lo que puede tardar sin trabar la ventana. */
public final class Tasks {

    private final Executor fondo;
    private final Executor pantalla;

    /**
     * Crea el ejecutor.
     *
     * @param fondo dónde se hace el trabajo
     * @param pantalla dónde se recibe el resultado: el único hilo que puede tocar la ventana
     */
    public Tasks(Executor fondo, Executor pantalla) {
        this.fondo = fondo;
        this.pantalla = pantalla;
    }

    /**
     * Hace un trabajo y entrega el resultado.
     *
     * @param <T> qué se obtiene
     * @param trabajo lo que puede tardar; no toca la ventana
     * @param listo recibe el resultado
     * @param fallo recibe el motivo, si el trabajo no se pudo hacer
     */
    public <T> void run(
            Supplier<T> trabajo, Consumer<T> listo, Consumer<String> fallo) {
        fondo.execute(() -> pantalla.execute(resultado(trabajo, listo, fallo)));
    }

    private static <T> Runnable resultado(
            Supplier<T> trabajo, Consumer<T> listo, Consumer<String> fallo) {
        try {
            T valor = trabajo.get();
            return () -> listo.accept(valor);
        } catch (RuntimeException error) {
            String motivo = error.getMessage() == null ? error.toString() : error.getMessage();
            return () -> fallo.accept(motivo);
        }
    }
}
