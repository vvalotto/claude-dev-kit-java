package club.reservas.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import club.reservas.domain.agenda.ReservaRechazada;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Lo que se guarda en PostgreSQL se vuelve a leer igual. Necesita Docker. */
@Testcontainers
class AgendasPostgresIT {

    private static final LocalDate LUNES = LocalDate.of(2027, 3, 15);
    private static final LocalDate MARTES = LocalDate.of(2027, 3, 16);
    private static final LocalDateTime ANTES = LocalDateTime.of(2027, 3, 10, 9, 30);

    /** Uno para toda la clase: arrancarlo lleva unos segundos. */
    @Container
    private static final PostgreSQLContainer BASE = new PostgreSQLContainer("postgres:18-alpine");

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
        repositorio().guardar(new Agenda("cancha-1", LUNES, reservas));

        assertEquals(reservas, repositorio().de("cancha-1", LUNES).reservas());
    }

    @Test
    void encuentraLaAgendaDeUnaReserva() {
        repositorio().guardar(new Agenda("cancha-1", LUNES, List.of(reserva("r-1", 10, "Ana"))));
        repositorio().guardar(new Agenda("cancha-2", MARTES, List.of(reserva("r-2", 10, "Eva"))));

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
                new Agenda("cancha\0", LUNES, List.of(reserva("r-1", 10, "Ana")));
        assertThrows(BaseNoDisponible.class, () -> repositorio().guardar(conNulo));
    }

    /** Uno nuevo cada vez, como en cada ejecución del programa. */
    private static AgendasPostgres repositorio() {
        return new AgendasPostgres(url());
    }

    private static String url() {
        return BASE.getJdbcUrl()
                + "&user="
                + BASE.getUsername()
                + "&password="
                + BASE.getPassword();
    }

    private static Reserva reserva(String numero, int hora, String nombre) {
        return new Reserva(
                numero, new Horario(LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0)), nombre);
    }
}
