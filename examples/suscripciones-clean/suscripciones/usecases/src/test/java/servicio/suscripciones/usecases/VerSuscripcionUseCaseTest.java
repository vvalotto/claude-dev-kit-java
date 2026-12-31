package servicio.suscripciones.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import servicio.suscripciones.entities.Email;
import servicio.suscripciones.entities.Plan;
import servicio.suscripciones.entities.Suscripcion;
import servicio.suscripciones.usecases.VerSuscripcionUseCase.Input;
import servicio.suscripciones.usecases.VerSuscripcionUseCase.Output;

class VerSuscripcionUseCaseTest {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);

    private final SuscripcionesEnMemoria suscripciones = new SuscripcionesEnMemoria();
    private final VerSuscripcionUseCase ver = new VerSuscripcionUseCase(suscripciones);

    @Test
    void muestraUnaActivaYDespuesCancelada() {
        Suscripcion ana =
                suscripciones.agregar(
                        Suscripcion.nueva(new Email("ana@mail.com"), Plan.PREMIUM, LUNES));
        assertEquals(
                new Output(1, "ana@mail.com", "premium", LUNES, null), ver.ejecutar(new Input(1)));

        ana.cancelar(LUNES);
        suscripciones.guardarBaja(ana);

        assertEquals(LUNES, ver.ejecutar(new Input(1)).baja());
    }

    @Test
    void unaQueNoExisteSeRechaza() {
        var error =
                assertThrows(SuscripcionInexistente.class, () -> ver.ejecutar(new Input(3)));
        assertEquals("No existe la suscripción 3", error.getMessage());
    }
}
