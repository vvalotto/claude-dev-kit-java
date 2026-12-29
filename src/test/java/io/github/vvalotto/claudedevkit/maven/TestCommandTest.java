package io.github.vvalotto.claudedevkit.maven;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Reemplaza Maven por un script que anota sus argumentos y deja los resultados indicados. */
@DisabledOnOs(OS.WINDOWS)
class TestCommandTest {

    private static final String REPORT = "reservas/target/surefire-reports/TEST-ReservaTest.xml";
    private static final String PASSING =
            """
            <testsuite tests="0">
              <testcase name="seSolapa" classname="ar.ReservaTest"/>
              <testcase name="vacia" classname="ar.ReservaTest$Bordes"/>
            </testsuite>
            """;

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        kit = new KitRunner(project, Clock.systemUTC());
        kit.write(
                "pom.xml",
                "<project><modules><module>reservas</module><module>socios/pom.xml</module>"
                        + "</modules></project>");
        kit.write("reservas/pom.xml", "<project/>");
        kit.write("socios/pom.xml", "<project/>");
        maven(0, "", REPORT, PASSING);
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                "unit | test -Dtest=*Test,!*BddTest -Dsurefire.failIfNoSpecifiedTests=false",
                "bdd | test -Dtest=*BddTest -Dsurefire.failIfNoSpecifiedTests=false",
                "all | verify",
            })
    void eligeLosTestsPorSuNombre(String suite, String expected) throws IOException {
        kit.passes("2 test(s) pasaron", "test", suite);
        assertTrue(arguments().endsWith("--fail-at-end " + expected), arguments());
    }

    @Test
    void losDeIntegracionNoCorrenLosUnitarios() throws IOException {
        maven(0, "", "socios/target/failsafe-reports/TEST-SocioIT.xml", PASSING);
        kit.passes("2 test(s) pasaron", "test", "integration", "--class", "SocioIT");
        assertTrue(arguments().contains("verify -Dtest=NingunTestUnitario"), arguments());
        assertTrue(arguments().contains("-Dit.test=SocioIT"), arguments());
    }

    @Test
    void puedeCorrerUnaClaseDeUnModulo() throws IOException {
        kit.passes("2", "test", "unit", "--module", "reservas/", "--class", "ReservaTest,OtroTest");
        assertTrue(arguments().contains("--projects reservas --also-make"), arguments());
        assertTrue(arguments().contains("-Dtest=ReservaTest,OtroTest "), arguments());
        kit.fails("No existe el módulo «nada»", "test", "unit", "--module", "nada");
    }

    @Test
    void informaCadaTestQueFalla() throws IOException {
        maven(
                1,
                "",
                REPORT,
                """
                <testsuite>
                  <testcase name="ok" classname="ar.ReservaTest"/>
                  <testcase name="saltado" classname="ar.ReservaTest"><skipped/></testcase>
                  <testcase name="seSolapa" classname="ar.ReservaTest">
                    <error type="java.lang.UnsupportedOperationException" message="falta"/>
                  </testcase>
                </testsuite>
                """);
        kit.fails(
                "ReservaTest.seSolapa — UnsupportedOperationException: falta", "test", "unit");
        assertTrue(kit.out().contains("1 de 2 test(s) fallaron"), kit.out());
    }

    @Test
    void unErrorDeCompilacionNoEsUnTestEnRojo() throws IOException {
        maven(1, "[ERROR] COMPILATION ERROR : \n[ERROR] Reserva.java:[3,5] falta ;\n"
                        + "[ERROR] -> [Help 1]\n[ERROR] To see the full stack trace, usá -e", null, null);
        kit.fails("no compila", "test", "unit");
        assertTrue(kit.out().contains("Reserva.java:[3,5] falta ;"), kit.out());
        assertFalse(kit.out().contains("Help"), kit.out());
        assertFalse(kit.out().contains("stack trace"), kit.out());
    }

    @Test
    void informaSiMavenFallaPorOtraCosa() throws IOException {
        maven(1, "[ERROR] No se pudo resolver x", REPORT, PASSING);
        kit.fails("No se pudo resolver x", "test", "unit");
    }

    @Test
    void ningunTestEjecutadoEsUnError() throws IOException {
        maven(0, "", null, null);
        kit.fails("No se ejecutó ningún test", "test", "unit");
    }

    @Test
    void noCuentaResultadosAnteriores() throws IOException {
        maven(0, "", null, null);
        kit.write(REPORT, PASSING);
        kit.write("reservas/target/bdd-results.xml", "<testsuite/>");
        kit.fails("No se ejecutó ningún test", "test", "bdd");
        assertFalse(Files.exists(project.resolve("reservas/target/bdd-results.xml")));
    }

    @Test
    void necesitaUnProyectoMaven() throws IOException {
        Files.delete(project.resolve("pom.xml"));
        kit.fails("No hay un pom.xml", "test", "unit");
        assertEquals(2, kit.run("test", "otro"));
    }

    private void maven(int exitCode, String output, String report, String content)
            throws IOException {
        StringBuilder script = new StringBuilder("echo \"$@\" > argumentos.txt\n");
        if (report != null) {
            kit.write("resultado.xml", content);
            script.append("mkdir -p $(dirname ").append(report).append(")\n");
            script.append("cp resultado.xml ").append(report).append('\n');
        }
        script.append("cat <<'FIN'\n").append(output).append("\nFIN\nexit ").append(exitCode);
        kit.write("mvnw", script.toString());
    }

    private String arguments() throws IOException {
        return Files.readString(project.resolve("argumentos.txt")).strip();
    }
}
