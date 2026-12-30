package io.github.vvalotto.claudedevkit.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Reemplaza Maven y CodeGuard por programas que dejan los resultados indicados. */
@DisabledOnOs(OS.WINDOWS)
class QualityCommandTest {

    private static final String RANGO = "dominio/src/main/java/r/Rango.java";
    private static final String PUERTO = "dominio/src/main/java/r/Puerto.java";
    private static final String CONFIG =
            """
            [codeguard]
            max_cyclomatic_complexity = 4
            [claude-dev-kit]
            min_coverage = 80
            """;
    private static final String ISSUE =
            """
            {"check": "%s", "severity": "%s", "message": "mal", "file": "R.java", "line": 3}""";

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        kit = new KitRunner(project, Clock.systemUTC());
        FakeCodeGuard.install(project.resolve(".claude/lib/codeguard.jar"));
        kit.write("softwarelimpio.toml", CONFIG);
        kit.write("pom.xml", "<project><modules><module>dominio</module></modules></project>");
        kit.write("dominio/pom.xml", "<project/>");
        kit.write(RANGO, "package r; public record Rango(int a) { public Rango {} }");
        kit.write(PUERTO, "package r; public interface Puerto {}");
        kit.write(
                "docs/plans/US-001-plan.md",
                "- [x] T1 — Rango\n  - `%s`\n  - `%s`\n".formatted(RANGO, PUERTO));
        kit.write(
                "mvnw",
                """
                echo "$@" >> maven.txt
                mkdir -p target dominio/target/site/jacoco
                mkdir -p dominio/target/surefire-reports dominio/target/failsafe-reports
                cp casos.xml dominio/target/surefire-reports/TEST-r.RangoTest.xml
                cp casos.xml dominio/target/surefire-reports/TEST-r.ReservasBddTest.xml
                cp casos.xml dominio/target/failsafe-reports/TEST-r.RangoIT.xml
                touch target/kit-jacoco.exec
                cp jacoco.xml dominio/target/site/jacoco/jacoco.xml
                """);
        kit.write("casos.xml", "<testsuite><testcase/><testcase/></testsuite>");
        codeGuard("true", 2, "[]");
        jacoco(9, 1, 2);
    }

    @Test
    void apruebaYGuardaElInforme() throws IOException {
        kit.passes("APROBADO — quality/reports/US-001-quality.json", "quality", "US-001");
        JsonNode report = report();
        assertEquals("US-001", report.path("us_id").asString());
        assertEquals(2, report.path("archivos").size());
        assertEquals(90.0, report.at("/metricas/coverage").asDouble());
        assertEquals(2, report.at("/metricas/cc_max").asInt());
        assertEquals(4, report.at("/umbrales/cc_max").asInt());
        assertEquals(2, report.at("/tests/unitarios").asInt());
        assertEquals(2, report.at("/tests/integracion").asInt());
        assertTrue(report.path("hallazgos").isEmpty());
    }

    @Test
    void analizaSoloLosArchivosDelPlan() throws IOException {
        kit.passes("APROBADO", "quality", "US-001");
        String arguments = Files.readString(project.resolve(FakeCodeGuard.ARGUMENTS));
        assertTrue(arguments.endsWith("softwarelimpio.toml " + RANGO + " " + PUERTO), arguments);
        String maven = Files.readString(project.resolve("maven.txt"));
        assertTrue(maven.contains("verify -Djacoco.destFile="), maven);
        assertTrue(maven.contains("jacoco-maven-plugin:report -Djacoco.dataFile="), maven);
    }

    @Test
    void rechazaPorCoberturaSalvoExcepcion() throws IOException {
        jacoco(1, 2, 1);
        kit.fails("cobertura 33.33% < 80.0%", "quality", "US-001");
        assertEquals("RECHAZADO", report().path("estado").asString());
        kit.fails("RECHAZADO", "quality", "US-001", "--accept", "cc=heredado");
        kit.passes("excepción aceptada", "quality", "US-001", "--accept", "cobertura=heredado");
        assertEquals("cobertura: heredado", report().path("observaciones").asString());
        assertEquals(2, kit.run("quality", "US-001", "--accept", "cobertura= "));
        assertEquals(2, kit.run("quality", "US-001", "--accept", "todo=si"));
    }

    @Test
    void mideElConstructorDelRecord() throws IOException {
        jacoco(9, 1, 5);
        kit.fails("record 'Rango' tiene complejidad 5", "quality", "US-001");
    }

    @Test
    void rechazaSeguridadComplejidadYErrores() throws IOException {
        for (String issue :
                new String[] {
                    ISSUE.formatted("security", "warning"),
                    ISSUE.formatted("complexity", "warning"),
                    ISSUE.formatted("general_rules", "error")
                }) {
            codeGuard("true", 2, "[" + issue + "]");
            kit.fails("R.java:3 — mal", "quality", "US-001");
        }
        codeGuard("true", 2, "[" + ISSUE.formatted("style", "warning") + "]");
        kit.passes("⚠️  style R.java:3 — mal", "quality", "US-001");
    }

    @Test
    void rechazaLoQueCodeGuardNoAnalizo() throws IOException {
        codeGuard("false", 2, "[]");
        kit.fails("quedó incompleto", "quality", "US-001");
        codeGuard("true", 1, "[]");
        kit.fails("analizó 1 de 2 archivos", "quality", "US-001");
        kit.write(
                FakeCodeGuard.ANSWER,
                """
                {"summary": {"total_files": 2, "complete": true, "known_issues": 3,
                 "checks_skipped": ["security", "spelling"]}}
                """);
        kit.fails("no ejecutó «security»", "quality", "US-001");
        assertTrue(kit.out().contains("3 hallazgo(s) omitidos"), kit.out());
    }

    @Test
    void unArchivoSinCodigoNoTieneCobertura() throws IOException {
        kit.write("docs/plans/US-001-plan.md", "- [x] T1 — Puerto\n  - `" + PUERTO + "`\n");
        codeGuard("true", 1, "[]");
        kit.passes("Cobertura: no aplica", "quality", "US-001");
        assertTrue(report().at("/metricas/coverage").isNull());
    }

    @Test
    void rechazaUnArchivoExcluidoDeJacoco() throws IOException {
        kit.write("jacoco.xml", "<report/>");
        kit.fails("JaCoCo no lo midió", "quality", "US-001");
    }

    @Test
    void informaLoQueFaltaConfigurar() throws IOException {
        kit.write("mvnw", "exit 0");
        kit.fails("JaCoCo no midió nada", "quality", "US-001");
        kit.write("mvnw", "echo '[ERROR] RangoTest.x falla'; exit 1");
        kit.fails("RangoTest.x falla", "quality", "US-001");
        Files.delete(project.resolve(FakeCodeGuard.ANSWER));
        kit.fails("código 2: configuración inválida", "quality", "US-001");
        kit.write(FakeCodeGuard.ANSWER, "nada");
        kit.fails("no devolvió un JSON", "quality", "US-001");
        Files.delete(project.resolve(".claude/lib/codeguard.jar"));
        kit.fails("Falta CodeGuard", "quality", "US-001");
    }

    @Test
    void exigeLaCoberturaMinima() throws IOException {
        kit.write("softwarelimpio.toml", "[codeguard]\n");
        kit.fails("Falta en softwarelimpio.toml la cobertura", "quality", "US-001");
        kit.write("softwarelimpio.toml", "[codeguard");
        kit.fails("softwarelimpio.toml no es válido", "quality", "US-001");
        Files.delete(project.resolve("softwarelimpio.toml"));
        kit.fails("No existe softwarelimpio.toml", "quality", "US-001");
    }

    private void codeGuard(String complete, int files, String results) throws IOException {
        kit.write(
                FakeCodeGuard.ANSWER,
                """
                {"summary": {"total_files": %d, "complete": %s, "checks_skipped": ["spelling"]},
                 "results": %s}
                """
                        .formatted(files, complete, results));
    }

    private void jacoco(int covered, int missed, int complexity) throws IOException {
        kit.write(
                "jacoco.xml",
                """
                <?xml version="1.0"?><!DOCTYPE report PUBLIC "-//JACOCO//DTD" "report.dtd">
                <report><package name="r">
                  <class name="r/Rango" sourcefilename="Rango.java">
                    <method name="&lt;init&gt;" line="7">
                      <counter type="COMPLEXITY" missed="1" covered="%d"/>
                    </method>
                  </class>
                  <class name="r/Puerto" sourcefilename="Puerto.java"/>
                  <sourcefile name="Rango.java">
                    <counter type="INSTRUCTION" missed="50" covered="0"/>
                    <counter type="LINE" missed="0" covered="1"/>
                    <counter type="BRANCH" missed="%d" covered="%d"/>
                  </sourcefile>
                  <sourcefile name="Puerto.java"/>
                </package></report>
                """
                        .formatted(complexity - 1, missed, covered - 1));
    }

    private JsonNode report() throws IOException {
        return JsonMapper.shared()
                .readTree(
                        Files.readString(project.resolve("quality/reports/US-001-quality.json")));
    }
}
