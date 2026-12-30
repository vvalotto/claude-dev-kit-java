package agenda.contactos.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/** Casos: docs/plans/US-001-test-design.md, T4. */
class ContactoServiceTest {

    private final ContactosEnMemoria contactos = new ContactosEnMemoria();
    private final ContactoService servicio = new ContactoService(contactos);

    @Test
    void sinContactosLaListaEstaVacia() {
        assertEquals(List.of(), servicio.todos());
    }

    @Test
    void ordenaPorNombre() {
        contactos.guardar(contacto(null, "Zoe"));
        contactos.guardar(contacto(null, "álvaro"));
        contactos.guardar(contacto(null, "Bea"));

        assertEquals(
                List.of("álvaro", "Bea", "Zoe"),
                servicio.todos().stream().map(Contacto::nombre).toList());
    }

    @Test
    void muestraUno() {
        Contacto ana = contactos.guardar(contacto(null, "Ana"));

        assertEquals(ana, servicio.ver(ana.id()));
    }

    @Test
    void verUnoInexistenteFalla() {
        var error = assertThrows(ContactoInexistente.class, () -> servicio.ver(9));

        assertTrue(error.getMessage().contains("9"));
    }

    @Test
    void creaUnContacto() {
        Contacto ana = servicio.guardar(contacto(null, "Ana"));

        assertEquals(contacto(1L, "Ana"), ana);
        assertEquals(List.of(ana), contactos.todos());
    }

    @Test
    void reemplazaUnContacto() {
        contactos.guardar(contacto(null, "Ana"));

        servicio.guardar(contacto(1L, "Bea"));

        assertEquals(List.of(contacto(1L, "Bea")), contactos.todos());
    }

    @Test
    void reemplazarUnoInexistenteNoGuarda() {
        assertThrows(
                ContactoInexistente.class, () -> servicio.guardar(contacto(9L, "Ana")));

        assertEquals(List.of(), contactos.todos());
    }

    @Test
    void borraUnContacto() {
        contactos.guardar(contacto(null, "Ana"));

        servicio.borrar(1);

        assertEquals(List.of(), contactos.todos());
    }

    @Test
    void borrarUnoInexistenteFalla() {
        assertThrows(ContactoInexistente.class, () -> servicio.borrar(9));
    }

    private static Contacto contacto(Long id, String nombre) {
        return new Contacto(id, nombre, nombre + "@mail.com", "2");
    }

    private static class ContactosEnMemoria implements Contactos {

        private final Map<Long, Contacto> porId = new TreeMap<>();

        @Override
        public List<Contacto> todos() {
            return List.copyOf(porId.values());
        }

        @Override
        public Optional<Contacto> buscar(long id) {
            return Optional.ofNullable(porId.get(id));
        }

        @Override
        public Contacto guardar(Contacto contacto) {
            long id = contacto.id() == null ? porId.size() + 1 : contacto.id();
            Contacto guardado =
                    new Contacto(id, contacto.nombre(), contacto.email(), contacto.telefono());
            porId.put(id, guardado);
            return guardado;
        }

        @Override
        public void borrar(long id) {
            porId.remove(id);
        }
    }
}
