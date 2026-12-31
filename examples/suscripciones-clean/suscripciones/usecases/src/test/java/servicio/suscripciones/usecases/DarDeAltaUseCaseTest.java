package servicio.suscripciones.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import servicio.suscripciones.entities.DatoInvalido;
import servicio.suscripciones.usecases.DarDeAltaUseCase.Input;
import servicio.suscripciones.usecases.DarDeAltaUseCase.Output;
import servicio.suscripciones.usecases.ports.EmailConSuscripcion;

class DarDeAltaUseCaseTest {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);
    private static final Clock RELOJ =
            Clock.fixed(Instant.parse("2027-03-15T12:00:00Z"), ZoneOffset.UTC);

    private final SuscripcionesEnMemoria suscripciones = new SuscripcionesEnMemoria();
    private final AvisosAnotados avisos = new AvisosAnotados();
    private final DarDeAltaUseCase alta = new DarDeAltaUseCase(suscripciones, avisos, RELOJ);

    @Test
    void creaLaSuscripcionYAvisa() {
        Output creada = alta.ejecutar(new Input("Ana@mail.com", "Premium"));

        assertEquals(new Output(1, "ana@mail.com", "premium", LUNES, true), creada);
        assertEquals(1, suscripciones.cantidad());
        assertEquals(List.of("alta ana@mail.com premium"), avisos.enviados);
    }

    @Test
    void siYaTieneUnaActivaNoAvisa() {
        alta.ejecutar(new Input("ana@mail.com", "basico"));

        var error =
                assertThrows(
                        EmailConSuscripcion.class,
                        () -> alta.ejecutar(new Input("ANA@mail.com", "premium")));

        assertEquals("ana@mail.com ya tiene una suscripción activa", error.getMessage());
        assertEquals(1, avisos.enviados.size());
    }

    @ParameterizedTest
    @CsvSource({"ana, basico", "ana@mail.com, oro", ","})
    void unDatoInvalidoNoGuardaNiAvisa(String email, String plan) {
        assertThrows(DatoInvalido.class, () -> alta.ejecutar(new Input(email, plan)));

        assertEquals(0, suscripciones.cantidad());
        assertEquals(List.of(), avisos.enviados);
    }

    @Test
    void siFallaElAvisoLaSuscripcionQueda() {
        avisos.fallan = true;

        Output creada = alta.ejecutar(new Input("ana@mail.com", "basico"));

        assertEquals(new Output(1, "ana@mail.com", "basico", LUNES, false), creada);
        assertEquals(1, suscripciones.cantidad());
    }
}
