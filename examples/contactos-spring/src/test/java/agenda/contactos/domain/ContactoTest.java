package agenda.contactos.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Casos: docs/plans/US-001-test-design.md, T1. */
class ContactoTest {

    @Test
    void conservaLosDatos() {
        Contacto ana = new Contacto(1L, "Ana Paz", "ana@mail.com", "2");

        assertEquals(1L, ana.id());
        assertEquals("Ana Paz", ana.nombre());
        assertEquals("ana@mail.com", ana.email());
        assertEquals("2", ana.telefono());
    }

    @Test
    void ordenaLosDatos() {
        assertEquals(
                new Contacto(null, "Ana", "ana@mail.com", "2"),
                new Contacto(null, " Ana ", " ANA@Mail.com ", " 2 "));
    }

    @Test
    void aceptaElEmailMasCorto() {
        assertEquals("a@b", new Contacto(null, "Ana", "a@b", "2").email());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void rechazaUnNombreVacio(String nombre) {
        assertRechaza("nombre", nombre, "ana@mail.com", "2");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void rechazaUnTelefonoVacio(String telefono) {
        assertRechaza("teléfono", "Ana", "ana@mail.com", telefono);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "ana", "@mail.com", "ana@", "a@b@c", "a na@mail.com"})
    void rechazaUnEmailMalEscrito(String email) {
        assertRechaza("email", "Ana", email, "2");
    }

    private static void assertRechaza(String dato, String nombre, String email, String telefono) {
        DatoInvalido error =
                assertThrows(
                        DatoInvalido.class, () -> new Contacto(null, nombre, email, telefono));
        assertTrue(error.getMessage().startsWith(dato + ": "), error.getMessage());
    }
}
