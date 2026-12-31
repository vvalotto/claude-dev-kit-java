package club.reservas.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.CodigoRepetido;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import club.reservas.domain.agenda.ReservaRechazada;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Lo que se guarda en PostgreSQL se vuelve a leer igual. */
class AgendasPostgresIT {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);
    private static final LocalDate MARTES = LocalDate.of(2027, 3, 16);
    private static final LocalDateTime ANTES = LocalDateTime.of(2027, 3, 10, 9, 30);

    /** Uno para toda la clase: arrancarlo lleva unos segundos. */
    private static EmbeddedPostgres base;

    @BeforeAll
    static void arrancar() throws IOException {
        base = EmbeddedPostgres.start();
    }

    @AfterAll
    static void apagar() throws IOException {
        base.close();
    }

    @BeforeEach
    void vaciar() throws SQLException {
        try (Connection conexion = DriverManager.getConnection(url());
                Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DROP TABLE IF EXISTS reservas");
        }
    }

    @Test
    void creaLaTablaLaPrimeraVez() {
        assertEquals(List.of(), repositorio().de("cancha-1", LUNES).reservas());
        assertEquals(Optional.empty(), repositorio().conReserva("r-1"));
    }

    @Test
    void otraInstanciaLeeLoGuardadoEnElMismoOrden() {
        List<Reserva> reservas = List.of(reserva("r-1", 15, "Íñigo"), reserva("r-2", 10, "Ana"));
        repositorio().guardar(agenda("cancha-1", LUNES, reservas));

        assertEquals(reservas, repositorio().de("cancha-1", LUNES).reservas());
    }

    @Test
    void encuentraLaAgendaDeUnaReserva() {
        repositorio().guardar(agenda("cancha-1", LUNES, List.of(reserva("r-1", 10, "Ana"))));
        repositorio().guardar(agenda("cancha-2", MARTES, List.of(reserva("r-2", 10, "Eva"))));

        Agenda agenda = repositorio().conReserva("r-2").orElseThrow();

        assertEquals("cancha-2", agenda.recurso());
        assertEquals(MARTES, agenda.fecha());
        assertEquals(List.of(reserva("r-2", 10, "Eva")), agenda.reservas());
    }

    @Test
    void guardarConservaLoQueOtroGuardoDespuesDeLaLectura() {
        Agenda mia = repositorio().de("cancha-1", LUNES);
        Agenda ajena = repositorio().de("cancha-1", LUNES);

        ajena.reservar(reserva("r-1", 10, "Ana"), ANTES);
        repositorio().guardar(ajena);
        mia.reservar(reserva("r-2", 11, "Bruno"), ANTES);
        repositorio().guardar(mia);

        assertEquals(
                List.of(reserva("r-1", 10, "Ana"), reserva("r-2", 11, "Bruno")),
                repositorio().de("cancha-1", LUNES).reservas());
    }

    @Test
    void rechazaSiOtroReservoDespuesDeLaLectura() {
        Agenda mia = repositorio().de("cancha-1", LUNES);
        Agenda ajena = repositorio().de("cancha-1", LUNES);
        ajena.reservar(reserva("r-1", 10, "Ana"), ANTES);
        repositorio().guardar(ajena);
        mia.reservar(reserva("r-2", 10, "Bruno"), ANTES);

        ReservaRechazada error =
                assertThrows(ReservaRechazada.class, () -> repositorio().guardar(mia));

        assertTrue(error.getMessage().contains("cancha-1 ya está reservado"), error.getMessage());
        assertEquals(
                List.of(reserva("r-1", 10, "Ana")),
                repositorio().de("cancha-1", LUNES).reservas());
    }

    @Test
    void unFalloDeLaBaseNoMuestraLaDireccion() {
        AgendasPostgres sinBase =
                new AgendasPostgres("jdbc:postgresql://localhost:1/club?user=club&password=secreta");

        BaseNoDisponible error =
                assertThrows(BaseNoDisponible.class, () -> sinBase.conReserva("r-1"));

        assertFalse(error.getMessage().contains("secreta"), error.getMessage());
    }

    @Test
    void unFalloAlGuardarNoSeConfundeConUnaSuperposicion() {
        Agenda conNulo =
                agenda("cancha\0", LUNES, List.of(reserva("r-1", 10, "Ana")));
        assertThrows(BaseNoDisponible.class, () -> repositorio().guardar(conNulo));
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

        assertThrows(CodigoRepetido.class, () -> repositorio().guardar(deOtraAna));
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

    /** Uno que no llega a confirmar retiene a los demás: al irse, siguen todos a la vez. */
    @Test
    void deVariosALaVezSeGuardaUnoYLosDemasSabenPorQueNo() throws Exception {
        Queue<Class<?>> errores = new ConcurrentLinkedQueue<>();
        repositorio().ultimoOrden("PERSONA");
        List<Thread> personas = new ArrayList<>();
        try (Connection conexion = DriverManager.getConnection(url());
                Statement sentencia = conexion.createStatement()) {
            conexion.setAutoCommit(false);
            sentencia.execute(
                    """
                    INSERT INTO reservas (numero, recurso, fecha, desde, hasta, nombre)
                    VALUES ('X-1', 'cancha-1', '2027-03-15', '10:00', '11:00', 'X')""");
            for (int orden = 1; orden <= 8; orden++) {
                String numero = "PERSONA-" + orden;
                personas.add(Thread.startVirtualThread(() -> pedir(numero, errores)));
            }
            esperarQueEstenRetenidos(8);
            conexion.rollback();
        }
        for (Thread persona : personas) {
            persona.join();
        }

        assertEquals(Collections.nCopies(7, ReservaRechazada.class), List.copyOf(errores));
    }

    private static void pedir(String numero, Queue<Class<?>> errores) {
        try {
            repositorio()
                    .guardar(agenda("cancha-1", LUNES, List.of(reserva(numero, 10, "Persona"))));
        } catch (RuntimeException error) {
            errores.add(error.getClass());
        }
    }

    private static void esperarQueEstenRetenidos(int cuantos) throws Exception {
        try (Connection conexion = DriverManager.getConnection(url());
                PreparedStatement sentencia =
                        conexion.prepareStatement(
                                "SELECT count(DISTINCT pid) FROM pg_locks WHERE NOT granted")) {
            int retenidos = 0;
            for (int intento = 0; intento < 200 && retenidos < cuantos; intento++) {
                Thread.sleep(50);
                try (ResultSet filas = sentencia.executeQuery()) {
                    filas.next();
                    retenidos = filas.getInt(1);
                }
            }
            assertEquals(cuantos, retenidos);
        }
    }

    /** Uno nuevo cada vez, como en cada ejecución del programa. */
    private static AgendasPostgres repositorio() {
        return new AgendasPostgres(url());
    }

    private static String url() {
        return base.getJdbcUrl("postgres", "postgres");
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
