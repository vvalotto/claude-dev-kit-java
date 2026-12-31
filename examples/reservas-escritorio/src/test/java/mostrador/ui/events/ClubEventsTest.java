package mostrador.ui.events;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tarea T2. Casos: docs/plans/US-001-test-design.md. */
class ClubEventsTest {

    private final ClubEvents eventos = new ClubEvents();
    private final List<Object> avisos = new ArrayList<>();

    @Test
    void avisaATodosLosQueEscuchan() {
        Turno turno =
                new Turno("cancha-1", LocalDate.EPOCH, LocalTime.of(10, 0), LocalTime.of(11, 0));
        eventos.alElegir(avisos::add);
        eventos.alElegir(avisos::add);
        eventos.alCambiar(() -> avisos.add("cambio"));
        eventos.elegir(turno);
        eventos.cambiar();
        assertEquals(List.of(turno, turno, "cambio"), avisos);
    }

    @Test
    void sinNadieQueEscucheNoPasaNada() {
        eventos.elegir(Turno.NINGUNO);
        eventos.cambiar();
        assertEquals(List.of(), avisos);
    }
}
