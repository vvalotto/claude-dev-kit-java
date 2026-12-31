package servicio.suscripciones.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class PlanTest {

    @ParameterizedTest
    @CsvSource({"basico, BASICO", "premium, PREMIUM", "' Premium ', PREMIUM"})
    void encuentraPorNombre(String nombre, Plan esperado) {
        assertEquals(esperado, Plan.de(nombre));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"oro", "basic", "básico"})
    void rechazaUnoQueNoExiste(String nombre) {
        var error = assertThrows(DatoInvalido.class, () -> Plan.de(nombre));
        assertEquals("plan: debe ser basico o premium", error.getMessage());
    }

    @ParameterizedTest
    @CsvSource({"BASICO, basico", "PREMIUM, premium"})
    void seNombraEnMinusculas(Plan plan, String esperado) {
        assertEquals(esperado, plan.nombre());
    }
}
