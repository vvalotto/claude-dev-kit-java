package sitio.reservas.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import club.reservas.api.ReservasApi.Turno;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import sitio.reservas.web.Franja.Estado;

class FranjaTest {

    private static final LocalTime DESDE = LocalTime.of(9, 0);
    private static final LocalTime HASTA = LocalTime.of(10, 0);
    private static final Turno ANA = new Turno(DESDE, HASTA, "ANA-1", "Ana");

    @Test
    void noCambiaSiCambiaLaListaRecibida() {
        List<Turno> recibida = new ArrayList<>(List.of(ANA));
        Franja franja = new Franja(DESDE, HASTA, Estado.OCUPADA, recibida);

        recibida.clear();

        assertEquals(List.of(ANA), franja.reservas());
    }

    @Test
    void susReservasNoSePuedenModificar() {
        List<Turno> reservas =
                new Franja(DESDE, HASTA, Estado.OCUPADA, new ArrayList<>(List.of(ANA))).reservas();

        assertThrows(UnsupportedOperationException.class, reservas::clear);
    }
}
