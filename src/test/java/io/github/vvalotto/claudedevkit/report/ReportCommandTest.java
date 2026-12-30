package io.github.vvalotto.claudedevkit.report;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportCommandTest {

    private static final String REPORT = "docs/reports/US-001-report.md";
    private static final String QUALITY = "quality/reports/US-001-quality.json";
    private static final String CONTEXT =
            """
            ---
            us_title: "Reservar {una} sala"
            us_priority: "Alta"
            us_points: 3
            profile: "generic-java"
            bdd: true
            ---
            """;
    private static final String APPROVED =
            """
            {"us_id": "US-001", "estado": "APROBADO", "archivos": [], "advertencias": [],
             "metricas": {"codeguard": {"errors": 0, "warnings": 2}, "cc_max": 4,
              "cc_promedio": 1.5, "coverage": 93.5},
             "tests": {"unitarios": 7, "integracion": 2},
             "umbrales": {"cc_max": 10, "coverage_min": 90.0}, "hallazgos": {},
             "excepciones": ["cc: heredado"]}
            """;

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        Instant now = Instant.parse("2026-12-30T12:00:00Z");
        kit = new KitRunner(project, Clock.fixed(now, ZoneOffset.UTC));
        kit.write("docs/plans/US-001-context.md", CONTEXT);
        kit.write(
                "docs/plans/US-001-plan.md",
                """
                - [x] T1 — Reserva
                  - `src/main/java/r/Reserva.java`
                  - Cubre: AC1, AC2
                """);
        kit.write("docs/plans/US-001-test-design.md", "## Verificación manual\n- AC3: el color\n");
        kit.write(
                "src/test/resources/features/US-001-reserva.feature",
                """
                Feature: Reserva
                  Scenario: AC2 — superpuesta
                  Scenario Outline: AC1 — libre
                  Scenario: AC4 — nueva
                """);
        kit.write(
                "target/bdd-results.xml",
                """
                <testsuite>
                  <testcase classname="Reserva" name="AC1 — libre - 1"><system-out/></testcase>
                  <testcase classname="Reserva" name="AC1 — libre - 2"><failure/></testcase>
                  <testcase classname="Reserva" name="AC2 — superpuesta"><system-out/></testcase>
                </testsuite>
                """);
        kit.write(QUALITY, APPROVED);
    }

    @Test
    void escribeLosDatosDeLaHistoria() throws IOException {
        kit.passes("faltan completar 4 sección(es)", "report", "US-001");
        String text = Files.readString(project.resolve(REPORT));
        for (String expected :
                new String[] {
                    "# Reporte de Implementación: US-001 - Reservar {una} sala",
                    "- ✅ **T1 — Reserva**: `src/main/java/r/Reserva.java` (cubre AC1, AC2)",
                    "| AC1 | libre | ❌ falla |\n| AC2 | superpuesta | ✅ pasa |\n| AC3 | — | verif",
                    "| AC4 | nueva | sin resultado |",
                    "| Unitarios | 7 |\n| Integración | 2 |\n| Escenarios BDD | 1 |",
                    "| 93.5% | ≥ 90.0% |",
                    "- cc: heredado",
                    "No hay tracking.",
                }) {
            assertTrue(text.contains(expected), () -> expected + "\n---\n" + text);
        }
        assertFalse(text.contains("kit report"), text);
    }

    @Test
    void incluyeLosTiemposDelTracking() throws IOException {
        kit.passes("", "track", "init", "US-001", "Reservar", "3", "salas");
        kit.passes("", "track", "start-phase", "9", "Reporte");
        kit.passes("", "report", "US-001");
        assertTrue(
                Files.readString(project.resolve(REPORT)).contains("| 9 | Reporte | en curso |"));
    }

    @Test
    void sinBddLoDice() throws IOException {
        kit.write("docs/plans/US-001-context.md", CONTEXT.replace("bdd: true", "bdd: false"));
        kit.passes("", "report", "US-001");
        assertTrue(
                Files.readString(project.resolve(REPORT)).contains("no incluye escenarios BDD"));
    }

    @Test
    void usaLaPlantillaDelProyecto() throws IOException {
        kit.write(
                ".claude/templates/reporting/implementation-report.md",
                "<!-- nota -->{US_ID} {POINTS} {REPORT_DATE} {OTRA_COSA}");
        kit.passes("faltan completar 0", "report", "US-001");
        kit.fails("variables sin reemplazar: {OTRA_COSA}", "report", "US-001", "--check");
        assertTrue(
                Files.readString(project.resolve(REPORT)).startsWith("US-001 3 2026-12-30"));
    }

    @Test
    void verificaQueEsteCompleto() throws IOException {
        kit.fails("No existe " + REPORT, "report", "US-001", "--check");
        kit.passes("", "report", "US-001");
        kit.fails("4 sección(es) sin completar", "report", "US-001", "--check");
        kit.fails("Ya existe " + REPORT, "report", "US-001");
        kit.write(REPORT, "# Listo");
        kit.passes("completo", "report", "US-001", "--check");
    }

    @Test
    void necesitaLaCalidadAprobada() throws IOException {
        kit.write(QUALITY, APPROVED.replace("APROBADO", "RECHAZADO"));
        kit.fails("La calidad no está aprobada", "report", "US-001");
        kit.write(QUALITY, "{");
        kit.fails("No se pudo leer", "report", "US-001");
        Files.delete(project.resolve(QUALITY));
        kit.fails("falta la Fase 7", "report", "US-001");
        Files.delete(project.resolve("target/bdd-results.xml"));
        kit.fails("falta la Fase 6", "report", "US-001");
    }
}
