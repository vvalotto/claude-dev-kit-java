package io.github.vvalotto.claudedevkit.check;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProfileCommandTest {

    private static final String SKILL = ".claude/skills/implement-us/";
    private static final String NAME = "mi-proyecto-custom";
    private static final String VALID =
            """
            {
              "profile_metadata": {"name": "mi-proyecto-custom"},
              "variables": {"architecture_pattern": {"default": "hexagonal"}},
              "component_structure": {"feature": {"base_path": "src/{bc}/"}},
              "test_framework_config": {"runner": "junit"},
              "quality_gates": {"_comment": "sugeridos", "coverage": {"min_percent": 90}},
              "design_guide": "guides/mi-proyecto-custom.md"
            }
            """;

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        kit = new KitRunner(project, Clock.systemUTC());
        kit.write(SKILL + "guides/mi-proyecto-custom.md", "# Guía");
        kit.write("src/x", "");
        kit.write(".claude/config.json", "{\"profile\": \"mi-proyecto-custom\"}");
    }

    @Test
    void aceptaUnoValido() throws IOException {
        write(VALID);
        kit.passes("Perfil mi-proyecto-custom — válido" + System.lineSeparator(), "profile", NAME);
    }

    @Test
    void laDivisionEnModulosEsUnaDeLasDelPerfil() throws IOException {
        String layouts =
                "\"module_layouts\": {\"suggested\": \"%s\", \"options\": {\"por-bc\": {}}},";
        write(VALID.replaceFirst("\\{", "{" + layouts.formatted("por-bc")));
        kit.fails("define module_layout «», que el perfil no admite", "profile", NAME);
        kit.write(
                ".claude/config.json",
                "{\"profile\": \"mi-proyecto-custom\", \"module_layout\": \"por-bc\"}");
        kit.passes("válido", "profile", NAME);
        write(VALID.replaceFirst("\\{", "{" + layouts.formatted("otra")));
        kit.fails("module_layouts.suggested debe ser una", "profile", NAME);
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            quoteCharacter = '\'',
            value = {
                "\"name\": \"mi- | \"name\": \"otro- | profile_metadata.name debe ser",
                "component_structure | otra | falta component_structure",
                "base_path | ruta | component_structure.feature no define base_path",
                "\"runner\" | \"otro\" | falta test_framework_config.runner",
                "90 | \"90\" | quality_gates.coverage.min_percent debe ser un número",
                "guides/mi | guides/tu | design_guide no existe",
                "design_guide | otra | falta design_guide",
            })
    void informaCadaError(String before, String after, String problem) throws IOException {
        write(VALID.replace(before, after));
        kit.fails(problem, "profile", NAME);
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            quoteCharacter = '\'',
            value = {
                "src/{bc} | contextos/{bc} | no existe todavía",
                "\"coverage\" | \"pylint\" | quality_gates.pylint: métrica desconocida",
                "\"default\" | \"otro\" | se usa el valor general",
            })
    void unAvisoNoLoHaceFallar(String before, String after, String warning) throws IOException {
        write(VALID.replace(before, after));
        kit.passes(warning, "profile", NAME);
        kit.passes("válido, con avisos", "profile", NAME);
    }

    @Test
    void tieneQueSerElPerfilActivo() throws IOException {
        write(VALID);
        kit.write(".claude/config.json", "{\"profile\": \"otro\"}");
        kit.fails("apunta a «otro»", "profile", NAME);
        Files.delete(project.resolve(".claude/config.json"));
        kit.passes("no sabrá qué perfil usar", "profile", NAME);
    }

    @Test
    void avisaSiEsUnaCopiaSinAdaptar() throws IOException {
        write(VALID);
        kit.write(
                SKILL + "customizations/generic-java.json",
                VALID.replace("mi-proyecto-custom\"}", "generic-java\"}"));
        kit.passes("idéntico a generic-java", "profile", NAME);
    }

    @Test
    void informaUnJsonInvalido() throws IOException {
        write("{ roto");
        kit.fails("no es un JSON válido", "profile", NAME);
        write("[]");
        kit.fails("tiene que ser un objeto", "profile", NAME);
        kit.fails("No existe", "profile", "inexistente");
    }

    @ParameterizedTest
    @CsvSource({
        "src/{bc}/, src", "app/api/{feature}/, app/api", "app/, app", "{bc}/x, ''", "a/b/{x}/c, a/b",
        "{bc}-dominio/src, ''", "ctx/pre{bc}/x, ctx"
    })
    void obtieneLaParteFijaDeUnaRuta(String template, String expected) {
        assertEquals(expected, Profile.fixedFolder(template));
    }

    private void write(String json) throws IOException {
        kit.write(SKILL + "customizations/" + NAME + ".json", json);
    }
}
