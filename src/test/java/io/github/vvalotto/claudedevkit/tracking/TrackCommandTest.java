package io.github.vvalotto.claudedevkit.tracking;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Los comandos de tracking, de punta a punta: argumentos, archivo guardado y salida. */
class TrackCommandTest {

    private static final String US = "US-001";

    private final MovingClock clock = new MovingClock();

    @TempDir private Path project;

    private String out;
    private String err;

    @BeforeEach
    void iniciarHistoria() {
        ok("init", US, "Reservar una sala", "3", "reservas");
    }

    @Test
    void distingueLasFasesQueAproboElUsuario() {
        ok("start-phase", "0", "Validación");
        ok("end-phase", "0");
        ok("start-phase", "1", "Escenarios");
        ok("end-phase", "1", "--approved");
        JsonNode phases = saved(US).get("phases");
        assertTrue(phases.get(0).get("auto_approved").asBoolean());
        assertFalse(phases.get(1).get("auto_approved").asBoolean());
    }

    @Nested
    class Iniciar {

        @Test
        void guardaLosDatosDeLaHistoria() {
            JsonNode metadata = saved(US).get("metadata");
            assertAll(
                    () -> assertEquals(US, metadata.get("us_id").asString()),
                    () -> assertEquals("Reservar una sala", metadata.get("us_title").asString()),
                    () -> assertEquals(3, metadata.get("us_points").asInt()),
                    () -> assertEquals("reservas", metadata.get("producto").asString()),
                    () -> assertEquals("1.0", metadata.get("tracking_version").asString()));
        }

        @Test
        void noPisaUnTrackingExistente() {
            ok("start-phase", "0", "Validación");
            fails("Ya existe tracking para US-001", "init", US, "Otra", "1", "reservas");
            assertEquals(1, saved(US).get("phases").size());
        }

        @Test
        void loReemplazaSiSeLoPiden() {
            ok("start-phase", "0", "Validación");
            ok("init", US, "Otra", "1", "reservas", "--replace");
            assertEquals(0, saved(US).get("phases").size());
        }

        @ParameterizedTest
        @ValueSource(strings = {"../US-1", "a/b", "", ".oculto"})
        void rechazaUnIdQueSaldriaDeLaCarpeta(String id) {
            fails("no es válido", "init", id, "Título", "1", "reservas");
        }

        @Test
        void losPuntosTienenQueSerUnNumero() {
            assertEquals(2, run("init", "US-002", "Título", "tres", "reservas"));
        }
    }

    @Nested
    class Fases {

        @Test
        void mideLoQueDuraUnaFase() {
            ok("start-phase", "0", "Validación");
            clock.advance(Duration.ofSeconds(90));
            ok("end-phase", "0");
            JsonNode phase = saved(US).get("phases").get(0);
            assertAll(
                    () -> assertEquals("completed", phase.get("status").asString()),
                    () -> assertEquals(90, phase.get("elapsed_seconds").asInt()),
                    () -> assertTrue(out.contains("1m 30s"), out));
        }

        @Test
        void continuaUnaFaseQueQuedoAbierta() {
            ok("start-phase", "3", "Implementación");
            clock.advance(Duration.ofMinutes(5));
            ok("start-phase", "3", "Implementación");
            ok("end-phase", "3");
            JsonNode phases = saved(US).get("phases");
            assertEquals(1, phases.size());
            assertEquals(300, phases.get(0).get("elapsed_seconds").asInt());
        }

        @Test
        void repetirUnaFaseCerradaAbreOtraEntrada() {
            ok("start-phase", "3", "Implementación");
            ok("end-phase", "3");
            String first = saved(US).get("phases").get(0).toString();
            clock.advance(Duration.ofMinutes(1));
            ok("start-phase", "3", "Implementación");
            ok("end-phase", "3");
            JsonNode phases = saved(US).get("phases");
            assertEquals(2, phases.size());
            assertEquals(first, phases.get(0).toString());
        }

        @Test
        void sePuedeVolverAUnaFaseAnteriorConOtraAbierta() {
            ok("start-phase", "5", "Integración");
            ok("start-phase", "3", "Implementación");
            ok("status");
            assertTrue(out.contains("Fase:     3 Implementación"), out);
            ok("end-phase", "3");
            ok("status");
            assertTrue(out.contains("Fase:     5 Integración"), out);
        }

        @Test
        void noCierraUnaFaseQueNoEstaAbierta() {
            fails("La fase 4 no está abierta", "end-phase", "4");
        }

        @ParameterizedTest
        @ValueSource(strings = {"10", "42"})
        void rechazaUnaFaseInexistente(String number) {
            fails("van de 0 a 9", "start-phase", number, "Otra");
        }
    }

    @Nested
    class Tareas {

        @BeforeEach
        void abrirFase() {
            ok("start-phase", "3", "Implementación");
            ok("start-task", "t1", "Crear Reserva", "dominio");
        }

        @Test
        void mideUnaTareaYAnotaSuArchivo() {
            clock.advance(Duration.ofSeconds(100));
            ok("end-task", "t1", "src/main/java/Reserva.java");
            JsonNode task = saved(US).get("phases").get(0).get("tasks").get(0);
            assertAll(
                    () -> assertEquals("completed", task.get("status").asString()),
                    () -> assertEquals(1.67, task.get("actual_minutes").asDouble()),
                    () ->
                            assertEquals(
                                    "src/main/java/Reserva.java",
                                    task.get("file_created").asString()));
        }

        @Test
        void elArchivoEsOpcional() {
            ok("end-task", "t1");
            assertTrue(
                    saved(US).get("phases").get(0).get("tasks").get(0).get("file_created")
                            .isNull());
        }

        @Test
        void noDuplicaUnaTareaAbierta() {
            fails("ya está abierta", "start-task", "t1", "Crear Reserva", "dominio");
        }

        @Test
        void noCierraUnaTareaDesconocida() {
            fails("La tarea t9 no está abierta", "end-task", "t9");
        }

        @Test
        void necesitaUnaFaseAbierta() {
            ok("end-phase", "3");
            fails("No hay fase activa", "start-task", "t2", "Otra", "test");
        }

        @Test
        void noAceptaEstimaciones() {
            assertEquals(2, run("start-task", "t2", "Otra", "test", "20"));
        }
    }

    @Nested
    class Pausas {

        @Test
        void elTiempoPausadoNoCuentaComoEfectivo() {
            clock.advance(Duration.ofMinutes(10));
            ok("pause", "Reunión");
            clock.advance(Duration.ofMinutes(30));
            ok("status");
            assertTrue(out.contains("en pausa"), out);
            assertTrue(out.contains("40 min (efectivo: 10 min)"), out);
            ok("resume");
            assertTrue(out.contains("pausa de 30m"), out);
            JsonNode pause = saved(US).get("pauses").get(0);
            assertAll(
                    () -> assertEquals("pause_001", pause.get("pause_id").asString()),
                    () -> assertEquals("Reunión", pause.get("reason").asString()),
                    () -> assertEquals(1800, pause.get("duration_seconds").asInt()));
        }

        @Test
        void noHayDosPausasALaVez() {
            ok("pause");
            fails("Ya hay una pausa activa", "pause");
        }

        @Test
        void noReanudaSinPausa() {
            fails("No hay pausa activa", "resume");
        }

        @Test
        void cerrarLaHistoriaTerminaLaPausa() {
            ok("pause");
            clock.advance(Duration.ofMinutes(5));
            ok("end");
            assertFalse(saved(US).get("pauses").get(0).get("resumed_at").isNull());
            assertEquals(0, saved(US).get("timeline").get("effective_seconds").asInt());
        }
    }

    @Nested
    class Cerrar {

        @Test
        void congelaLosTotales() {
            clock.advance(Duration.ofMinutes(20));
            ok("end");
            clock.advance(Duration.ofDays(3));
            ok("report", US);
            assertTrue(out.contains("| Total | 20m |"), out);
        }

        @Test
        void avisaQueQuedaronFasesAbiertas() {
            ok("start-phase", "2", "Plan");
            ok("end");
            assertTrue(out.contains("Fases sin cerrar, que quedan sin medir: 2"), out);
        }

        @Test
        void sinFasesAbiertasNoAvisa() {
            ok("start-phase", "2", "Plan");
            ok("end-phase", "2");
            ok("end");
            assertFalse(out.contains("sin cerrar"), out);
        }

        @Test
        void unaHistoriaCerradaNoSeModifica() {
            ok("end");
            fails("ya está cerrado", "start-phase", "1", "BDD", "--us-id", US);
            fails("ya está cerrado", "end", US);
        }
    }

    @Nested
    class HistoriaEnCurso {

        @Test
        void avisaSiNoHayNinguna() {
            ok("end");
            fails("No hay tracking activo", "status");
        }

        @Test
        void siHayMasDeUnaPideElegir() {
            ok("init", "INC-2.0", "Incremento", "1", "reservas");
            fails("INC-2.0, US-001", "status");
            ok("status", "--us-id", "INC-2.0");
            assertTrue(out.contains("Incremento"), out);
        }

        @Test
        void avisaSiLaPedidaNoExiste() {
            fails("No existe tracking para «US-404»", "status", "--us-id", "US-404");
        }

        @Test
        void informaLasFasesCompletadasSinRepetir() {
            for (String number : List.of("2", "0", "2")) {
                ok("start-phase", number, "Fase");
                ok("end-phase", number);
            }
            ok("status");
            assertTrue(out.contains("Fases completadas: 0 2" + System.lineSeparator()), out);
        }

        @Test
        void unArchivoDaniadoSeInformaConSuNombre() throws IOException {
            Files.writeString(file("US-002"), "{ roto");
            fails("US-002-tracking.json", "status");
        }

        @Test
        void unArchivoSinDatosSeInforma() throws IOException {
            Files.writeString(file("US-002"), "{}");
            fails("le faltan datos", "status", "--us-id", "US-002");
        }
    }

    @Nested
    class Reportes {

        @Test
        void elReporteIncluyeFasesPausasYMetricas() {
            ok("start-phase", "3", "Implementación");
            ok("start-task", "t1", "Crear Reserva", "dominio");
            clock.advance(Duration.ofMinutes(90));
            ok("end-task", "t1");
            ok("end-phase", "3");
            ok("pause", "Almuerzo | café");
            ok("report");
            assertAll(
                    () -> assertTrue(out.contains("| 3 | Implementación | 1h 30m | 1 |"), out),
                    () -> assertTrue(out.contains("Almuerzo \\| café"), out),
                    () -> assertTrue(out.contains("| Tiempo en tareas | 90.0 min (1.5 h) |"), out),
                    () -> assertTrue(out.contains("| Por punto | 30.0 min |"), out));
        }

        @Test
        void elTiempoDeUnaFaseRepetidaNoSeCuentaDosVeces() {
            ok("start-phase", "7", "Calidad");
            clock.advance(Duration.ofMinutes(1));
            ok("start-phase", "3", "Implementación");
            clock.advance(Duration.ofMinutes(10));
            ok("end-phase", "3");
            clock.advance(Duration.ofMinutes(2));
            ok("pause");
            clock.advance(Duration.ofMinutes(30));
            ok("resume");
            clock.advance(Duration.ofMinutes(3));
            ok("end-phase", "7");
            assertTrue(out.contains("6m"), out);
            ok("report");
            assertTrue(out.contains("| 7 | Calidad | 6m |"), out);
            assertTrue(out.contains("| 3 | Implementación | 10m |"), out);
        }

        @Test
        void elHistorialVaDeLaMasRecienteALaMasAntigua() {
            ok("end");
            clock.advance(Duration.ofDays(1));
            ok("init", "INC-2.0", "Un título mucho más largo que lo que entra en la tabla", "2", "p");
            ok("history");
            assertTrue(out.indexOf("INC-2.0") < out.indexOf(US), out);
            assertTrue(out.contains("| Un título mucho más largo que lo que ent... |"), out);
            assertTrue(out.contains("| Puntos | 5 |"), out);
            ok("history", "--last", "1");
            assertFalse(out.contains(US), out);
        }

        @Test
        void elHistorialVacioSeInforma() throws IOException {
            Files.delete(file(US));
            fails("No hay historias medidas", "history");
        }

        @Test
        void elLimiteTieneQueSerPositivo() {
            fails("1 o más", "history", "--last", "0");
        }
    }

    /** Archivo real de claude-dev-kit, con las estimaciones que guardaban sus versiones viejas. */
    @Test
    void leeUnArchivoDelKitBase() throws IOException {
        try (var sample = getClass().getResourceAsStream("US-900-tracking.json")) {
            Files.copy(sample, file("US-900"));
        }
        ok("end-task", "t1", "--us-id", "US-900");
        JsonNode task = saved("US-900").get("phases").get(0).get("tasks").get(0);
        assertEquals("completed", task.get("status").asString());
        assertFalse(task.has("estimated_minutes"));
    }

    @Test
    void sinSubcomandoMuestraLaAyuda() {
        assertEquals(2, run());
        assertTrue(err.contains("start-phase"), err);
    }

    private void ok(String... args) {
        assertEquals(0, run(args), () -> err);
    }

    private void fails(String message, String... args) {
        assertEquals(1, run(args), () -> out + err);
        assertTrue(err.contains(message), err);
    }

    private int run(String... args) {
        List<String> all = new ArrayList<>(List.of("track"));
        all.addAll(List.of(args));
        KitRunner kit = new KitRunner(project, clock);
        int code = kit.run(all.toArray(String[]::new));
        out = kit.out();
        err = kit.err();
        return code;
    }

    private Path file(String id) {
        return project.resolve(".claude/tracking/" + id + "-tracking.json");
    }

    private JsonNode saved(String id) {
        return JsonMapper.shared().readTree(file(id));
    }

    /** Reloj que avanza solo cuando el test lo pide. */
    private static final class MovingClock extends Clock {

        private Instant now = Instant.parse("2026-12-29T12:00:00.123456Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }
    }
}
