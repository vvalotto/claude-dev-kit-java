package io.github.vvalotto.claudedevkit.check;

import static org.junit.jupiter.api.Assertions.assertFalse;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Usa los resultados que escribió Cucumber 8.1.0 en un proyecto real, con tres historias. */
class BddResultsCommandTest {

    private static final String MODULE = "reservas/";
    private static final String PASSING =
            """
            Feature: Reserva (US-001)

              Scenario: AC1 — reserva sin conflicto
                Given una sala
                When reservo de 9 a 10
                Then la reserva se confirma

              Scenario: AC2 — reserva superpuesta
                Given una sala reservada de 9 a 11
                When reservo de 10 a 12
                Then la reserva se rechaza
            """;

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        kit = new KitRunner(project, Clock.systemUTC());
        try (var sample = getClass().getResourceAsStream("bdd-results.xml")) {
            results(new String(sample.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void pasaSiTodosSeEjecutaron() throws IOException {
        feature("US-001", PASSING);
        kit.passes("2 escenario(s) ejecutados", "bdd-results", "US-001", "--criteria", "2");
    }

    @Test
    void reconoceLosEjemplosDeUnScenarioOutline() throws IOException {
        feature("US-001", PASSING + scenario("Scenario Outline: AC3 — x").replace("AC3 — x", "AC4 — bordes"));
        kit.passes("3 escenario(s)", "bdd-results", "US-001", "--manual", "3");
    }

    @Test
    void unPasoSinImplementarFalla() throws IOException {
        feature("US-001", PASSING + scenario("Scenario: AC3 — paso sin implementar"));
        kit.fails("escenario fallido: AC3 — paso sin implementar", "bdd-results", "US-001");
    }

    @Test
    void detectaUnEscenarioQueNoSeEjecuto() throws IOException {
        feature("US-001", PASSING + scenario("Scenario: AC3 — agregado después"));
        kit.fails("no se ejecutó", "bdd-results", "US-001");
    }

    @Test
    void detectaUnEscenarioQuePasaSinEjecutarPasos() throws IOException {
        feature(
                "US-003",
                "Feature: Cabecera en ingles y keywords en español (US-003)\n"
                        + scenario("Scenario: AC1 — trampa de pytest-bdd"));
        kit.fails("pasó sin ejecutar ningún paso", "bdd-results", "US-003");
    }

    @Test
    void noConfundeElMismoCriterioDeOtraHistoria() throws IOException {
        feature("US-009", "Feature: Otra (US-009)\n" + scenario("Scenario: AC1 — en español"));
        kit.fails("no se ejecutó", "bdd-results", "US-009");
    }

    @Test
    void unEscenarioSaltadoNoCuentaComoAprobado() throws IOException {
        feature("US-001", PASSING);
        results(
                """
                <testsuite>
                <testcase classname="Reserva (US-001)" name="AC1 — reserva sin conflicto"><skipped/></testcase>
                </testsuite>
                """);
        kit.fails("escenario saltado: AC1", "bdd-results", "US-001");
    }

    @Test
    void necesitaLosResultados() throws IOException {
        feature("US-001", PASSING);
        kit.fails("primero ejecutá", "bdd-results", "US-001", "--junit", "otro.xml");
        results("no es xml");
        kit.fails("no son un XML válido", "bdd-results", "US-001");
        assertFalse(kit.err().contains("Exception"), kit.err());
    }

    private void feature(String story, String text) throws IOException {
        kit.write(MODULE + "src/test/resources/features/" + story + "-x.feature", text);
    }

    private void results(String xml) throws IOException {
        kit.write(MODULE + "target/bdd-results.xml", xml);
    }

    private static String scenario(String header) {
        return "\n  " + header + "\n    Given a\n    When b\n    Then c\n";
    }
}
