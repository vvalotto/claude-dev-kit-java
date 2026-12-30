package agenda.contactos.web;

import agenda.contactos.domain.Contacto;

/** Un contacto, como lo muestra la API. */
record ContactoResponse(long id, String nombre, String email, String telefono) {

    static ContactoResponse de(Contacto contacto) {
        return new ContactoResponse(
                contacto.id(), contacto.nombre(), contacto.email(), contacto.telefono());
    }
}
