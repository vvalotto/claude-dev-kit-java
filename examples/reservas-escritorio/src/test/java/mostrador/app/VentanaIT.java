package mostrador.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.TimeoutException;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tareas T5 a T7, con la ventana real. Casos: docs/plans/US-001-test-design.md. */
class VentanaIT {

    private final Mostrador mostrador = new Mostrador();

    @BeforeEach
    void abrir() throws TimeoutException {
        mostrador.abrir();
    }

    @AfterEach
    void cerrar() throws TimeoutException {
        Mostrador.cerrar();
    }

    @Test
    void reservaSoloConElTeclado() {
        assertEquals("cancha", mostrador.foco());
        mostrador.tecla(KeyCode.TAB, KeyCode.TAB, KeyCode.TAB);
        assertEquals("10:00 a 11:00 · Libre", mostrador.foco());
        mostrador.tecla(KeyCode.SPACE);
        assertEquals("cancha-1, 15/03/2027, de 10:00 a 11:00", mostrador.texto("horario"));
        mostrador.tecla(KeyCode.TAB, KeyCode.TAB);
        assertEquals("nombre", mostrador.foco());
        mostrador.escribir("José ñandú");
        mostrador.tecla(KeyCode.ENTER);
        mostrador.esperar();
        assertEquals("Reserva confirmada: JOSE-1", mostrador.texto("mensaje"));
        assertEquals("nombre", mostrador.foco());
    }

    @Test
    void unDiaMalEscritoVuelveAlAnterior() {
        mostrador.escribirDia("30/02/2027");
        assertEquals("15/03/2027", mostrador.dia());
        mostrador.escribirDia("16/3/2027");
        assertEquals("16/03/2027", mostrador.dia());
        assertEquals("08:00 a 09:00 · Libre", mostrador.horarios().getFirst());
    }

    @Test
    void mientrasGuardaNoSePuedeCambiarElNombre() {
        mostrador.elegirHora("10:00");
        mostrador.escribirNombre("Ana");
        mostrador.confirmar();
        mostrador.escribirNombre("Beto");
        assertEquals("Reservando…", mostrador.botonConfirmar().getText());
        mostrador.esperar();
        assertEquals("Reserva confirmada: ANA-1", mostrador.texto("mensaje"));
        assertEquals("", mostrador.nombre());
    }

    @Test
    void elegirDeNuevoElMismoHorarioLoDejaElegido() {
        mostrador.elegirHora("10:00");
        mostrador.elegirHora("10:00");
        assertTrue(mostrador.hora("10:00").isSelected());
        assertFalse(mostrador.botonConfirmar().isDisabled());
    }
}
