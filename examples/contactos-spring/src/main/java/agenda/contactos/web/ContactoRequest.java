package agenda.contactos.web;

import agenda.contactos.domain.Contacto;
import io.swagger.v3.oas.annotations.media.Schema;

/** Datos para crear o reemplazar un contacto. */
record ContactoRequest(
        @Schema(example = "Ana Paz") String nombre,
        @Schema(example = "ana@mail.com") String email,
        @Schema(example = "343 555 1234") String telefono) {

    Contacto aContacto(Long id) {
        return new Contacto(id, nombre, email, telefono);
    }
}
