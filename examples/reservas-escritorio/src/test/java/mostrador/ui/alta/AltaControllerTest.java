package mostrador.ui.alta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import mostrador.ClubDePrueba;
import mostrador.ui.alta.AltaModel.Estado;
import mostrador.ui.events.Turno;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tarea T6. Casos: docs/plans/US-001-test-design.md. */
class AltaControllerTest {

    private static final Turno A_LAS_10 = turno(10);
    private static final Turno A_LAS_11 = turno(11);

    private final ClubDePrueba club = new ClubDePrueba();
    private final List<AltaModel> pantallas = new ArrayList<>();
    private final List<String> cambios = new ArrayList<>();
    private final AltaController controlador =
            new AltaController(
                    club.api, club.tasks(Runnable::run), club.eventos, pantallas::add);

    @BeforeEach
    void empezar() {
        club.eventos.alCambiar(() -> cambios.add("cambio"));
        controlador.empezar();
    }

    @Test
    void sinHorarioNoSePuedeConfirmar() {
        assertFalse(pantalla().puedeConfirmar());
        assertEquals("Elegí un horario libre de la lista", pantalla().horario());
        controlador.confirmar();
        club.terminarTareas();
        assertEquals(1, pantallas.size());
    }

    @Test
    void reservaYQuedaListoParaOtraPersona() {
        completar("Ana Paz");
        assertEquals("cancha-1, 15/03/2027, de 10:00 a 11:00", pantalla().horario());
        controlador.confirmar();
        club.terminarTareas();
        assertEquals(
                new AltaModel(
                        Turno.NINGUNO, "", Estado.CONFIRMADO, "Reserva confirmada: ANA-1"),
                pantalla());
        assertEquals(List.of("cambio"), cambios);
    }

    @Test
    void mientrasGuardaNoSePuedeConfirmarDeNuevo() {
        completar("Ana");
        controlador.confirmar();
        assertTrue(pantalla().guardando());
        assertFalse(pantalla().puedeConfirmar());
        controlador.confirmar();
        club.terminarTareas();
        assertEquals("Reserva confirmada: ANA-1", pantalla().mensaje());
        assertEquals(List.of("cambio"), cambios);
    }

    @Test
    void siMientrasGuardaSeEligeOtroHorarioLoConserva() {
        completar("Ana");
        controlador.confirmar();
        club.eventos.elegir(A_LAS_11);
        assertTrue(pantalla().guardando());
        club.terminarTareas();
        assertEquals("Reserva confirmada: ANA-1", pantalla().mensaje());
        assertEquals(A_LAS_11, pantalla().turno());
    }

    @Test
    void unRechazoMuestraElMotivoYConservaElNombre() {
        completar("Ana");
        club.reservar("cancha-1", "10:00", "11:00", "Beto");
        controlador.confirmar();
        club.terminarTareas();
        assertEquals(Estado.RECHAZADO, pantalla().estado());
        assertEquals(
                "cancha-1 ya está reservado el 2027-03-15 de 10:00 a 11:00",
                pantalla().mensaje());
        assertEquals("Ana", pantalla().nombre());
        assertEquals(List.of("cambio"), cambios);
    }

    @Test
    void sinNombreDiceQueFalta() {
        completar(" ");
        controlador.confirmar();
        club.terminarTareas();
        assertEquals("Falta el nombre de quien reserva", pantalla().mensaje());
        assertTrue(pantalla().puedeConfirmar());
    }

    @Test
    void siNoSePuedeGuardarLoDiceYSePuedeReintentar() {
        completar("Ana");
        club.fallar("No se pudo escribir el archivo");
        controlador.confirmar();
        club.terminarTareas();
        assertEquals("No se pudo escribir el archivo", pantalla().mensaje());
        club.fallar("");
        controlador.confirmar();
        club.terminarTareas();
        assertEquals("Reserva confirmada: ANA-1", pantalla().mensaje());
    }

    @Test
    void elMensajeSeBorraAlElegirPeroNoAlSoltar() {
        completar("");
        controlador.confirmar();
        club.terminarTareas();
        club.eventos.elegir(Turno.NINGUNO);
        assertEquals("Falta el nombre de quien reserva", pantalla().mensaje());
        club.eventos.elegir(A_LAS_11);
        assertEquals("", pantalla().mensaje());
        assertEquals(Estado.LISTO, pantalla().estado());
    }

    private void completar(String nombre) {
        club.eventos.elegir(A_LAS_10);
        controlador.escribir(nombre);
    }

    private AltaModel pantalla() {
        return pantallas.getLast();
    }

    private static Turno turno(int hora) {
        return new Turno(
                "cancha-1", ClubDePrueba.HOY, LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0));
    }
}
