package sitio.reservas.web;

import java.util.Objects;

/**
 * Lo que se escribió en el formulario, sin validar: eso lo hace el negocio.
 *
 * @param recurso la cancha
 * @param fecha el día, como «2027-03-15»
 * @param desde hora en que empieza, como «10:00»
 * @param hasta hora en que termina
 * @param nombre quién reserva
 */
record ReservaForm(String recurso, String fecha, String desde, String hasta, String nombre) {

    /** Deja vacío lo que no llegó. */
    ReservaForm {
        recurso = Objects.requireNonNullElse(recurso, "");
        fecha = Objects.requireNonNullElse(fecha, "");
        desde = Objects.requireNonNullElse(desde, "");
        hasta = Objects.requireNonNullElse(hasta, "");
        nombre = Objects.requireNonNullElse(nombre, "");
    }
}
