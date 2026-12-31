package club.reservas.domain.agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tarea T1. Casos: docs/plans/US-004-test-design.md. */
class CodigoTest {

    @ParameterizedTest
    @CsvSource({
        "Victor, VICTOR",
        "María José Pérez, MARIA",
        "Íñigo, INIGO",
        "' ana  paz ', ANA",
        "D'Angelo, DANGELO",
        "3 Ana, ANA",
        "李雷 Li, LI",
        "李雷, RESERVA",
        "123, RESERVA",
        "'', RESERVA",
    })
    void elPrefijoEsLaPrimeraPalabraConLetras(String nombre, String prefijo) {
        assertEquals(prefijo, Codigo.prefijo(nombre));
    }

    @ParameterizedTest
    @CsvSource({
        "ANA-1, 1",
        "ANA-120, 120",
        "ANA-999999999, 999999999",
        "ANA-9999999999, 0",
        "ANABEL-3, 0",
        "ANA-, 0",
        "ANA-1x, 0",
        "ANA, 0",
        "34c8188d-15d6-4237-bf01-ae33c7d3ff63, 0",
    })
    void leeElOrdenSoloDeSusCodigos(String numero, int orden) {
        assertEquals(orden, Codigo.orden("ANA", numero));
    }

    @Test
    void seEscribeConElPrefijoYElOrden() {
        assertEquals("VICTOR-2", new Codigo("VICTOR", 2).toString());
    }
}
