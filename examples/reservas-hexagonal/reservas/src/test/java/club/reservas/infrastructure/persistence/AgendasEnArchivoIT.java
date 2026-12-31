package club.reservas.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.CodigoRepetido;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import club.reservas.domain.agenda.ReservaRechazada;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Lo que se guarda se vuelve a leer igual. Casos: docs/plans/US-001-test-design.md. */
class AgendasEnArchivoIT {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);
    private static final LocalDate MARTES = LocalDate.of(2027, 3, 16);

    @TempDir private Path carpeta;
    private Path archivo;

    @BeforeEach
    void elegirArchivo() {
        archivo = carpeta.resolve("datos/reservas.txt");
    }

    @Test
    void sinArchivoNoHayReservas() {
        assertEquals(List.of(), repositorio().de("cancha-1", LUNES).reservas());
        assertEquals(Optional.empty(), repositorio().conReserva("r-1"));
    }

    @Test
    void otraInstanciaLeeLoGuardadoEnElMismoOrden() {
        List<Reserva> reservas = List.of(reserva("r-1", 15, "Ana"), reserva("r-2", 10, "Bruno"));
        repositorio().guardar(agenda("cancha-1", LUNES, reservas));

        assertEquals(reservas, repositorio().de("cancha-1", LUNES).reservas());
    }

    @Test
    void guardarUnaAgendaConservaLasDemas() {
        Reserva lunes = reserva("r-1", 10, "Ana");
        Reserva martes = reserva("r-2", 10, "Bruno");
        Reserva otraCancha = reserva("r-3", 10, "Carla");
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(lunes)));
        repositorio().guardar(agenda("cancha-1", MARTES, List.of(martes)));
        repositorio().guardar(agenda("cancha-2", LUNES, List.of(otraCancha)));

        Reserva nueva = reserva("r-4", 12, "Diego");
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(nueva)));

        assertEquals(List.of(lunes, nueva), repositorio().de("cancha-1", LUNES).reservas());
        assertEquals(List.of(martes), repositorio().de("cancha-1", MARTES).reservas());
        assertEquals(List.of(otraCancha), repositorio().de("cancha-2", LUNES).reservas());
    }

    @Test
    void encuentraLaAgendaDeUnaReserva() {
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(reserva("r-1", 10, "Ana"))));
        repositorio().guardar(agenda("cancha-2", MARTES, List.of(reserva("r-2", 10, "Eva"))));

        Agenda agenda = repositorio().conReserva("r-2").orElseThrow();

        assertEquals("cancha-2", agenda.recurso());
        assertEquals(MARTES, agenda.fecha());
        assertEquals(Optional.empty(), repositorio().conReserva("r-9"));
    }

    @Test
    void conservaTabulacionesSaltosYAcentos() {
        List<Reserva> reservas = List.of(reserva("r-1", 10, "Íñigo\tdel\nRío + 50%"));
        repositorio().guardar(agenda("salón\tazul", LUNES, reservas));

        assertEquals(reservas, repositorio().de("salón\tazul", LUNES).reservas());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "faltan campos, r-1|cancha-1|2027-03-15|10:00|11:00",
        "fecha ilegible, r-1|cancha-1|hoy|10:00|11:00|Ana",
        "horario imposible, r-1|cancha-1|2027-03-15|11:00|10:00|Ana"
    })
    void avisaQueElArchivoEstaDanado(String caso, String linea) throws IOException {
        Files.createDirectories(archivo.getParent());
        Files.writeString(archivo, linea.replace('|', '\t') + "\n");

        UncheckedIOException error =
                assertThrows(
                        UncheckedIOException.class, () -> repositorio().de("cancha-1", LUNES));
        assertTrue(error.getMessage().contains(archivo.toString()), error.getMessage());
    }

    @Test
    void avisaQueNoPuedeLeer() throws IOException {
        Files.createDirectories(archivo);
        assertThrows(UncheckedIOException.class, () -> repositorio().conReserva("r-1"));
    }

    @Test
    void avisaQueNoPuedeEscribir() throws IOException {
        Files.writeString(carpeta.resolve("datos"), "ocupa el lugar de la carpeta");
        Agenda agenda = agenda("cancha-1", LUNES, List.of(reserva("r-1", 10, "Ana")));
        assertThrows(UncheckedIOException.class, () -> repositorio().guardar(agenda));
    }

    @Test
    void conservaLoQueOtroGuardoDespuesDeLaLectura() {
        Reserva deAna = reserva("r-1", 10, "Ana");
        Reserva deEva = reserva("r-2", 11, "Eva");

        repositorio().guardar(agenda("cancha-1", LUNES, List.of(deAna)));
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(deEva)));

        assertEquals(List.of(deAna, deEva), repositorio().de("cancha-1", LUNES).reservas());
    }

    @Test
    void rechazaLaQueSeSuperponeConOtraGuardadaDespuesDeLaLectura() {
        Reserva deAna = reserva("r-1", 10, "Ana");
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(deAna)));
        Agenda vieja = agenda("cancha-1", LUNES, List.of(reserva("r-2", 10, "Eva")));

        var error = assertThrows(ReservaRechazada.class, () -> repositorio().guardar(vieja));

        assertTrue(error.getMessage().contains("10:00 a 11:00"), error.getMessage());
        assertEquals(List.of(deAna), repositorio().de("cancha-1", LUNES).reservas());
    }

    @Test
    void leerMientrasOtroGuardaMuestraLoYaGuardado() throws Exception {
        List<Reserva> guardadas = List.of(reserva("r-1", 10, "Ana"));
        repositorio().guardar(agenda("cancha-1", LUNES, guardadas));

        Thread otro = Thread.startVirtualThread(this::guardarMuchasVeces);

        while (otro.isAlive()) {
            assertEquals(guardadas, repositorio().de("cancha-1", LUNES).reservas());
        }
        otro.join();
    }

    private void guardarMuchasVeces() {
        for (int vez = 0; vez < 300; vez++) {
            repositorio().guardar(agenda("cancha-2", LUNES, List.of()));
        }
    }

    @Test
    void daElUltimoOrdenEntreTodasLasAgendas() {
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(reserva("ANA-10", 10, "Ana"))));
        repositorio()
                .guardar(
                        agenda(
                                "cancha-2",
                                MARTES,
                                List.of(
                                        reserva("ANA-9", 10, "Ana"),
                                        reserva("ANABEL-30", 11, "Anabel"),
                                        reserva("34c8188d-15d6", 12, "Ana"))));

        assertEquals(10, repositorio().ultimoOrden("ANA"));
        assertEquals(0, repositorio().ultimoOrden("EVA"));
    }

    @Test
    void dosPersonasConElMismoNombreYHorarioNoSonLaMismaReserva() {
        List<Reserva> deAna = List.of(reserva("ANA-1", 10, "Ana"));
        repositorio().guardar(agenda("cancha-1", LUNES, deAna));
        Agenda deOtraAna = agenda("cancha-1", LUNES, deAna);

        assertThrows(ReservaRechazada.class, () -> repositorio().guardar(deOtraAna));
    }

    @Test
    void volverAGuardarNoRepiteLasQueYaEstaban() {
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(reserva("ANA-1", 10, "Ana"))));
        Agenda cargada = repositorio().de("cancha-1", LUNES);
        cargada.reservar(reserva("EVA-1", 11, "Eva"), LUNES.minusDays(5).atStartOfDay());

        repositorio().guardar(cargada);

        assertEquals(2, repositorio().de("cancha-1", LUNES).reservas().size());
    }

    @Test
    void encuentraSinDistinguirMayusculas() {
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(reserva("ANA-1", 10, "Ana"))));

        assertTrue(repositorio().conReserva("ana-1").isPresent());
    }

    @Test
    void rechazaUnCodigoQueYaTieneOtraReservaYNoLaPierde() {
        List<Reserva> deAna = List.of(reserva("ANA-1", 10, "Ana"));
        repositorio().guardar(agenda("cancha-1", LUNES, deAna));
        Agenda deOtra = agenda("cancha-2", MARTES, List.of(reserva("ANA-1", 10, "Ana Paz")));

        assertThrows(CodigoRepetido.class, () -> repositorio().guardar(deOtra));

        assertEquals(deAna, repositorio().de("cancha-1", LUNES).reservas());
        assertEquals(List.of(), repositorio().de("cancha-2", MARTES).reservas());
    }

    /** Uno nuevo cada vez, como en cada ejecución del programa. */
    private AgendasEnArchivo repositorio() {
        return new AgendasEnArchivo(archivo);
    }

    /** Como la vería quien la cargó antes de que otro guardara: solo tiene reservas nuevas. */
    private static Agenda agenda(String recurso, LocalDate fecha, List<Reserva> nuevas) {
        Agenda agenda = new Agenda(recurso, fecha, List.of());
        nuevas.forEach(reserva -> agenda.reservar(reserva, fecha.minusDays(5).atStartOfDay()));
        return agenda;
    }

    private static Reserva reserva(String numero, int hora, String nombre) {
        return new Reserva(
                numero, new Horario(LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0)), nombre);
    }
}
