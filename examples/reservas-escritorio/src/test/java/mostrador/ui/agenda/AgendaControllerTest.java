package mostrador.ui.agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import mostrador.ClubDePrueba;
import mostrador.ui.events.Turno;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tarea T5. Casos: docs/plans/US-001-test-design.md. */
class AgendaControllerTest {

    private final ClubDePrueba club = new ClubDePrueba();
    private final List<AgendaModel> pantallas = new ArrayList<>();
    private final List<Turno> elegidos = new ArrayList<>();
    private final AgendaController controlador =
            new AgendaController(
                    club.api,
                    ClubDePrueba.OFERTA,
                    ClubDePrueba.RELOJ,
                    club.tasks(Runnable::run),
                    club.eventos,
                    pantallas::add);

    @BeforeEach
    void escuchar() {
        club.eventos.alElegir(elegidos::add);
    }

    @Test
    void empiezaConLaPrimeraCanchaYElDiaDeHoy() {
        controlador.empezar();
        assertEquals("Buscando los horarios…", pantalla().aviso());
        assertEquals(List.of(), pantalla().franjas());
        club.terminarTareas();
        assertEquals("cancha-1", pantalla().cancha());
        assertEquals(ClubDePrueba.HOY, pantalla().dia());
        assertEquals(4, pantalla().franjas().size());
        assertEquals("", pantalla().aviso());
    }

    @Test
    void cambiarDeCanchaSueltaElHorarioElegido() {
        abrir();
        controlador.elegir(pantalla().franjas().get(2));
        controlador.ver("cancha-2", ClubDePrueba.HOY.plusDays(1));
        club.terminarTareas();
        assertEquals("cancha-2", pantalla().cancha());
        assertEquals(Turno.NINGUNO, pantalla().elegido());
        assertEquals(Turno.NINGUNO, elegidos.getLast());
    }

    @Test
    void eligeSoloUnHorarioLibre() {
        abrir();
        Franja pasada = pantalla().franjas().get(0);
        Franja libre = pantalla().franjas().get(2);
        controlador.elegir(pasada);
        assertEquals(List.of(), elegidos);
        controlador.elegir(libre);
        assertTrue(pantalla().esElegida(libre));
        assertFalse(pantalla().esElegida(pasada));
        assertEquals(List.of(pantalla().elegido()), elegidos);
    }

    @Test
    void alCambiarLasReservasConservaElElegidoSiSigueLibre() {
        abrir();
        controlador.elegir(pantalla().franjas().get(2));
        club.reservar("cancha-1", "11:00", "12:00", "Beto");
        club.eventos.cambiar();
        club.terminarTareas();
        assertEquals("11:00 a 12:00 · Ocupado · BETO-1, Beto", texto(3));
        assertTrue(pantalla().esElegida(pantalla().franjas().get(2)));
        assertEquals(1, elegidos.size());
    }

    @Test
    void alCambiarLasReservasSueltaElElegidoSiSeOcupo() {
        abrir();
        controlador.elegir(pantalla().franjas().get(2));
        club.reservar("cancha-1", "10:00", "11:00", "Beto");
        club.eventos.cambiar();
        club.terminarTareas();
        assertEquals(Turno.NINGUNO, pantalla().elegido());
        assertEquals(Turno.NINGUNO, elegidos.getLast());
    }

    @Test
    void loElegidoMientrasSeBuscaNoSePierde() {
        abrir();
        controlador.empezar();
        controlador.elegir(pantalla().franjas().get(2));
        club.terminarTareas();
        assertEquals("", pantalla().aviso());
        assertTrue(pantalla().esElegida(pantalla().franjas().get(2)));
    }

    @Test
    void unaRespuestaQueLlegaTardeNoSeMuestra() {
        controlador.empezar();
        controlador.ver("cancha-2", ClubDePrueba.HOY);
        club.terminarLaUltima();
        int mostradas = pantallas.size();
        club.terminarTareas();
        assertEquals("cancha-2", pantalla().cancha());
        assertEquals(mostradas, pantallas.size());
    }

    @Test
    void siNoSePuedeLeerLoDiceYSePuedeReintentar() {
        club.fallar("No se pudo leer el archivo");
        abrir();
        assertEquals("No se pudo leer el archivo", pantalla().aviso());
        assertEquals(List.of(), pantalla().franjas());
        club.fallar("");
        abrir();
        assertEquals("", pantalla().aviso());
        assertEquals(4, pantalla().franjas().size());
    }

    @Test
    void siElNegocioRechazaElPedidoMuestraElMotivo() {
        controlador.ver(" ", ClubDePrueba.HOY);
        club.terminarTareas();
        assertEquals("Falta el recurso que se reserva", pantalla().aviso());
        assertEquals(List.of(), pantalla().franjas());
    }

    private void abrir() {
        controlador.empezar();
        club.terminarTareas();
    }

    private AgendaModel pantalla() {
        return pantallas.getLast();
    }

    private String texto(int hora) {
        return pantalla().franjas().get(hora).texto();
    }
}
