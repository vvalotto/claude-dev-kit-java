package agenda.contactos.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import agenda.contactos.domain.Contacto;
import agenda.contactos.domain.EmailRepetido;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Los contactos en una base real. Spring deshace los cambios después de cada test. */
@DataJpaTest
@Import(ContactosJpa.class)
@ActiveProfiles("test")
class ContactosJpaIT {

    private final ContactosJpa contactos;

    @Autowired
    ContactosJpaIT(ContactosJpa contactos) {
        this.contactos = contactos;
    }

    @Test
    void leeLoQueGuardo() {
        Contacto ana = contactos.guardar(nuevo("Ana", "ana@mail.com"));

        assertEquals(new Contacto(ana.id(), "Ana", "ana@mail.com", "2"), ana);
        assertEquals(Optional.of(ana), contactos.buscar(ana.id()));
        assertEquals(List.of(ana), contactos.todos());
    }

    @Test
    void reemplazaSinAgregarOtro() {
        Long id = contactos.guardar(nuevo("Ana", "ana@mail.com")).id();
        Contacto otra = new Contacto(id, "Ana Sol", "sol@mail.com", "3");

        assertEquals(otra, contactos.guardar(otra));
        assertEquals(List.of(otra), contactos.todos());
    }

    @Test
    void borraElContacto() {
        Long id = contactos.guardar(nuevo("Ana", "ana@mail.com")).id();

        contactos.borrar(id);

        assertEquals(Optional.empty(), contactos.buscar(id));
        assertEquals(List.of(), contactos.todos());
    }

    @Test
    void borrarUnoInexistenteNoHaceNada() {
        Contacto ana = contactos.guardar(nuevo("Ana", "ana@mail.com"));

        contactos.borrar(ana.id() + 1);

        assertEquals(List.of(ana), contactos.todos());
    }

    @Test
    void laBaseRechazaUnEmailRepetidoAlCrear() {
        contactos.guardar(nuevo("Ana", "ana@mail.com"));
        Contacto otra = nuevo("Otra", "ana@mail.com");

        EmailRepetido error = assertThrows(EmailRepetido.class, () -> contactos.guardar(otra));

        assertEquals("Ya existe un contacto con el email ana@mail.com", error.getMessage());
    }

    @Test
    void laBaseRechazaUnEmailRepetidoAlReemplazar() {
        contactos.guardar(nuevo("Ana", "ana@mail.com"));
        Long id = contactos.guardar(nuevo("Zoe", "zoe@mail.com")).id();
        Contacto zoe = new Contacto(id, "Zoe", "ana@mail.com", "2");

        assertThrows(EmailRepetido.class, () -> contactos.guardar(zoe));
    }

    private static Contacto nuevo(String nombre, String email) {
        return new Contacto(null, nombre, email, "2");
    }
}
