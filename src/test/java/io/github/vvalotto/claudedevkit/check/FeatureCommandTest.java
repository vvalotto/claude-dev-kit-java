package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FeatureCommandTest {

    private static final String FOLDER = "src/test/resources/features/";
    private static final String VALID =
            """
            Feature: Alta de producto (US-042)
              Como operador
              Quiero dar de alta productos

              Background:
                Given que la aplicación está iniciada

              Scenario: AC1 — Alta exitosa
                When el usuario completa el formulario
                And confirma
                Then el producto aparece en el listado

              Scenario: AC2 — Alta con nombre vacío
                Given que el nombre está vacío
                When el usuario confirma
                Then se muestra un error
            """;

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() {
        kit = new KitRunner(project, Clock.systemUTC());
    }

    @Test
    void aceptaUnoValido() throws IOException {
        write(VALID);
        kit.passes("2 escenario(s) para 2 criterio(s)", "feature", "US-042", "--criteria", "2");
    }

    @Test
    void loEncuentraEnUnModulo() throws IOException {
        kit.write("contextos/reservas/" + FOLDER + "US-042-alta.feature", VALID);
        kit.passes("US-042-alta.feature", "feature", "US-042");
    }

    @Test
    void noMiraLasCopiasDeTarget() throws IOException {
        kit.write("target/" + FOLDER + "US-042-alta.feature", VALID);
        kit.fails("en ningún módulo", "feature", "US-042");
    }

    @Test
    void unaHistoriaTieneUnSoloArchivo() throws IOException {
        write(VALID);
        kit.write("socios/" + FOLDER + "US-042-otro.feature", VALID);
        kit.fails("Hay más de un", "feature", "US-042");
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "Dado que algo", "Cuando algo", "Entonces algo", "Y algo", "Escenario: AC3 — x",
                "Característica: x", "Antecedentes:"
            })
    void rechazaPalabrasClaveEnEspaniol(String line) throws IOException {
        write(VALID + "    " + line + "\n");
        kit.fails("línea 17: palabra clave en español", "feature", "US-042");
    }

    @Test
    void unTextoQueEmpiezaParecidoNoEsUnaPalabraClave() throws IOException {
        write(VALID.replace("Como operador", "Yerba, Entrada y Dadores de alta"));
        kit.passes("2 escenario(s)", "feature", "US-042");
    }

    @ParameterizedTest
    @ValueSource(strings = {"Example: AC3 — x", "Scenario Template: AC3 — x", "Rule: x"})
    void rechazaSinonimosQueNoContaria(String line) throws IOException {
        write(VALID + "  " + line + "\n");
        kit.fails("usar Feature y Scenario", "feature", "US-042");
    }

    @Test
    void rechazaElComentarioDeIdioma() throws IOException {
        write("# language: es\n" + VALID);
        kit.fails("no usar «# language:»", "feature", "US-042");
    }

    @Test
    void aceptaEtiquetasYTextoLibreEntreComillas() throws IOException {
        write(
                VALID.replace("  Scenario: AC1", "  @lento\n  Scenario: AC1")
                        .replace(
                                "    And confirma\n",
                                "    And confirma\n      \"\"\"\n      Dado un texto\n      \"\"\"\n"));
        kit.passes("2 escenario(s)", "feature", "US-042");
    }

    @ParameterizedTest
    @CsvSource({
        "AC1 — Alta exitosa, Alta exitosa, el nombre debe ser",
        "Then se muestra un error, , falta Then",
        "Given que la aplicación está iniciada, , falta Given",
        "When el usuario completa el formulario, , «And» sin un Given",
        "Feature: Alta, Alta, falta la línea",
    })
    void informaLoQueFalta(String before, String after, String problem) throws IOException {
        write(VALID.replace(before, after == null ? "" : after));
        kit.fails(problem, "feature", "US-042");
    }

    @Test
    void cadaCriterioNecesitaUnEscenario() throws IOException {
        write(VALID);
        kit.fails("criterios sin escenario: AC3, AC4", "feature", "US-042", "--criteria", "4");
        kit.passes("", "feature", "US-042", "--criteria", "4", "--manual", "3,4");
        kit.fails("inexistentes (la historia tiene 1): AC2", "feature", "US-042", "--criteria", "1");
    }

    @Test
    void sinCantidadDeCriteriosDetectaLosHuecos() throws IOException {
        write(VALID.replace("AC1 —", "AC3 —"));
        kit.fails("criterios sin escenario: AC1", "feature", "US-042");
    }

    @Test
    void rechazaUnArchivoVacio() throws IOException {
        write("");
        kit.fails("2 problema(s)", "feature", "US-042");
    }

    private void write(String text) throws IOException {
        kit.write(FOLDER + "US-042-alta.feature", text);
    }
}
