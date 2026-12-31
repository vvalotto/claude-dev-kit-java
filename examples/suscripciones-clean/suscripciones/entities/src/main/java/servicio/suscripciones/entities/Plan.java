package servicio.suscripciones.entities;

import java.util.Arrays;
import java.util.Locale;

/** Los planes que se pueden contratar. */
public enum Plan {
    /** Acceso a lo principal. */
    BASICO,
    /** Acceso a todo. */
    PREMIUM;

    /**
     * El plan con ese nombre, sin distinguir mayúsculas ni espacios alrededor.
     *
     * @throws DatoInvalido si no existe
     */
    public static Plan de(String nombre) {
        String buscado = nombre == null ? "" : nombre.strip().toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(plan -> plan.nombre().equals(buscado))
                .findFirst()
                .orElseThrow(() -> new DatoInvalido("plan", "debe ser basico o premium"));
    }

    /** Su nombre en minúsculas. */
    public String nombre() {
        return name().toLowerCase(Locale.ROOT);
    }
}
