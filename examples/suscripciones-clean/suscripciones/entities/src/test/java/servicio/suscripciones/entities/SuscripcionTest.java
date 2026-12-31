package servicio.suscripciones.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class SuscripcionTest {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);
    private static final Email ANA = new Email("ana@mail.com");

    @Test
    void unaNuevaEstaActivaYSinNumero() {
        Suscripcion nueva = Suscripcion.nueva(ANA, Plan.BASICO, LUNES);

        assertNull(nueva.id());
        assertEquals(ANA, nueva.email());
        assertEquals(Plan.BASICO, nueva.plan());
        assertEquals(LUNES, nueva.alta());
        assertNull(nueva.baja());
    }

    @Test
    void alCancelarGuardaLaFecha() {
        Suscripcion suscripcion = new Suscripcion(7L, ANA, Plan.BASICO, LUNES, null);

        suscripcion.cancelar(LUNES.plusDays(1));

        assertEquals(LUNES.plusDays(1), suscripcion.baja());
    }

    @Test
    void noSeCancelaDosVeces() {
        Suscripcion cancelada = new Suscripcion(7L, ANA, Plan.BASICO, LUNES, LUNES);

        var error =
                assertThrows(
                        SuscripcionYaCancelada.class, () -> cancelada.cancelar(LUNES.plusDays(1)));

        assertEquals("La suscripción 7 ya estaba cancelada", error.getMessage());
        assertEquals(LUNES, cancelada.baja());
    }
}
