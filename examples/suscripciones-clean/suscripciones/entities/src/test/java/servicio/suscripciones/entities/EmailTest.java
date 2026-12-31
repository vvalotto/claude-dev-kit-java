package servicio.suscripciones.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class EmailTest {

    @ParameterizedTest
    @ValueSource(strings = {"ana@mail.com", "ANA@Mail.com", "  ana@mail.com "})
    void normalizaLaDireccion(String escrita) {
        assertEquals("ana@mail.com", new Email(escrita).direccion());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "ana", "@mail.com", "ana@", "ana@@mail.com", "ana paz@mail.com"})
    void rechazaLoQueNoEsUnaDireccion(String escrita) {
        var error = assertThrows(DatoInvalido.class, () -> new Email(escrita));
        assertEquals("email: debe tener la forma usuario@dominio", error.getMessage());
    }
}
