package servicio.suscripciones.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import servicio.suscripciones.entities.Email;
import servicio.suscripciones.entities.Plan;
import servicio.suscripciones.entities.Suscripcion;
import servicio.suscripciones.entities.SuscripcionYaCancelada;
import servicio.suscripciones.usecases.CancelarUseCase.Input;
import servicio.suscripciones.usecases.CancelarUseCase.Output;

class CancelarUseCaseTest {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);
    private static final Clock MARTES =
            Clock.fixed(Instant.parse("2027-03-16T12:00:00Z"), ZoneOffset.UTC);

    private final SuscripcionesEnMemoria suscripciones = new SuscripcionesEnMemoria();
    private final AvisosAnotados avisos = new AvisosAnotados();
    private final CancelarUseCase cancelar = new CancelarUseCase(suscripciones, avisos, MARTES);

    @BeforeEach
    void suscribirAAna() {
        suscripciones.agregar(Suscripcion.nueva(new Email("ana@mail.com"), Plan.BASICO, LUNES));
    }

    @Test
    void guardaLaBajaYAvisa() {
        assertEquals(cancelada(true), cancelar.ejecutar(new Input(1)));

        assertEquals(LUNES.plusDays(1), suscripciones.buscar(1).orElseThrow().baja());
        assertEquals(List.of("baja ana@mail.com"), avisos.enviados);
    }

    @Test
    void unaQueNoExisteSeRechaza() {
        var error =
                assertThrows(
                        SuscripcionInexistente.class, () -> cancelar.ejecutar(new Input(2)));

        assertEquals("No existe la suscripción 2", error.getMessage());
        assertEquals(List.of(), avisos.enviados);
    }

    @Test
    void unaYaCanceladaNoAvisaDeNuevo() {
        cancelar.ejecutar(new Input(1));

        assertThrows(SuscripcionYaCancelada.class, () -> cancelar.ejecutar(new Input(1)));

        assertEquals(1, avisos.enviados.size());
    }

    @Test
    void siFallaElAvisoLaBajaQueda() {
        avisos.fallan = true;

        assertEquals(cancelada(false), cancelar.ejecutar(new Input(1)));

        assertEquals(LUNES.plusDays(1), suscripciones.buscar(1).orElseThrow().baja());
    }

    private static Output cancelada(boolean avisado) {
        return new Output(1, "ana@mail.com", "basico", LUNES, LUNES.plusDays(1), avisado);
    }
}
