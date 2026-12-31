package club.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import club.reservas.infrastructure.persistence.AgendasEnArchivo;
import club.reservas.infrastructure.persistence.AgendasPostgres;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** El programa completo, sin System.exit. Casos: docs/plans/US-001-test-design.md. */
class ClubIT {

    private static final Clock RELOJ =
            Clock.fixed(Instant.parse("2027-03-10T09:30:00Z"), ZoneOffset.UTC);

    @TempDir private Path carpeta;
    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errores = new ByteArrayOutputStream();

    @Test
    void cadaReservaRecibeOtroNumeroYSeVeEnOtraEjecucion() {
        String primera = reservar("10:00", "11:00");
        String segunda = reservar("11:00", "12:00");
        assertNotEquals(primera, segunda);

        assertEquals(0, atender("ver", segunda));
        assertEquals("cancha-1, 2027-03-15, 11:00 a 12:00, a nombre de Ana\n", texto(salida));
        assertEquals("", texto(errores));
    }

    @Test
    void muestraLaAgendaDeUnDia() {
        reservar("10:00", "11:00");

        assertEquals(0, atender("agenda", "cancha-1", "2027-03-15"));
        assertEquals("cancha-1, 2027-03-15, ocupado: 10:00 a 11:00 (ANA-1, Ana)\n", texto(salida));
    }

    @Test
    void unRechazoVaALosErroresConCodigo1() {
        assertEquals(1, atender("ver", "r-9"));
        assertEquals("", texto(salida));
        assertTrue(texto(errores).contains("r-9"));
    }

    @ParameterizedTest(name = "«{0}»")
    @ValueSource(strings = {"", "ver", "reservar cancha-1", "borrar r-1", "a b c d e f"})
    void unComandoIncompletoMuestraLaAyuda(String comando) {
        assertEquals(1, atender(comando.isEmpty() ? new String[0] : comando.split(" ")));
        assertTrue(texto(errores).startsWith("Uso:"), texto(errores));
    }

    @Test
    void unArchivoDanadoSeInformaSinDetallesInternos() throws IOException {
        Files.writeString(carpeta.resolve("reservas.txt"), "esto no es una reserva\n");
        assertEquals(1, atender("ver", "r-1"));
        assertTrue(texto(errores).startsWith("Hay una línea dañada en "), texto(errores));
    }

    @ParameterizedTest(name = "«{0}»")
    @NullSource
    @ValueSource(strings = {"", " "})
    void sinDireccionDeBaseUsaElArchivo(String base) {
        assertInstanceOf(AgendasEnArchivo.class, Club.agendas(base));
    }

    @Test
    void conDireccionDeBaseLaUsa() {
        assertInstanceOf(AgendasPostgres.class, Club.agendas("jdbc:postgresql://localhost/club"));
    }

    @Test
    void siLaBaseNoRespondeLoInformaConCodigo1() {
        Club club = new Club(Club.agendas("jdbc:postgresql://localhost:1/club"), RELOJ);
        assertEquals(1, club.atender(flujo(salida), flujo(errores), "ver", "r-1"));
        assertTrue(texto(errores).contains("base de datos"), texto(errores));
    }

    private String reservar(String desde, String hasta) {
        assertEquals(0, atender("reservar", "cancha-1", "2027-03-15", desde, hasta, "Ana"));
        String respuesta = texto(salida).strip();
        return respuesta.substring(respuesta.lastIndexOf(' ') + 1);
    }

    /** Crea un Club nuevo cada vez, como en cada ejecución del programa. */
    private int atender(String... args) {
        salida.reset();
        errores.reset();
        return new Club(new AgendasEnArchivo(carpeta.resolve("reservas.txt")), RELOJ)
                .atender(flujo(salida), flujo(errores), args);
    }

    private static PrintStream flujo(ByteArrayOutputStream bytes) {
        return new PrintStream(bytes, true, StandardCharsets.UTF_8);
    }

    private static String texto(ByteArrayOutputStream bytes) {
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
