package servicio.suscripciones.adapters.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import servicio.suscripciones.adapters.controllers.SuscripcionController.Ficha;
import servicio.suscripciones.adapters.controllers.SuscripcionController.Resultado;
import servicio.suscripciones.usecases.CancelarUseCase;
import servicio.suscripciones.usecases.DarDeAltaUseCase;
import servicio.suscripciones.usecases.VerSuscripcionUseCase;

/** Los casos de uso se reemplazan: acá solo se prueba la traducción. */
class SuscripcionControllerTest {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);
    private static final Ficha ACTIVA =
            new Ficha(7, "ana@mail.com", "basico", "activa", LUNES, null);
    private static final Ficha CANCELADA =
            new Ficha(7, "ana@mail.com", "basico", "cancelada", LUNES, LUNES);

    @Test
    void alCrearMuestraLaSuscripcionActiva() {
        assertEquals(
                new Resultado(ACTIVA, true), controller(null).crear("ana@mail.com", "basico"));
    }

    @Test
    void alCancelarMuestraLaBaja() {
        assertEquals(new Resultado(CANCELADA, false), controller(null).cancelar(7));
    }

    @Test
    void elEstadoSaleDeLaBaja() {
        assertEquals(ACTIVA, controller(null).ver(7));
        assertEquals(CANCELADA, controller(LUNES).ver(7));
    }

    private static SuscripcionController controller(LocalDate baja) {
        return new SuscripcionController(
                new DarDeAltaUseCase(null, null, null) {
                    @Override
                    public Output ejecutar(Input pedido) {
                        return new Output(7, pedido.email(), pedido.plan(), LUNES, true);
                    }
                },
                new CancelarUseCase(null, null, null) {
                    @Override
                    public Output ejecutar(Input pedido) {
                        return new Output(
                                pedido.id(), "ana@mail.com", "basico", LUNES, LUNES, false);
                    }
                },
                new VerSuscripcionUseCase(null) {
                    @Override
                    public Output ejecutar(Input pedido) {
                        return new Output(pedido.id(), "ana@mail.com", "basico", LUNES, baja);
                    }
                });
    }
}
