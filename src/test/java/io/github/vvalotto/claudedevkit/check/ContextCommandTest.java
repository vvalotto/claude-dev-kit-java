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

class ContextCommandTest {

    private static final String VALID =
            """
            ---
            us_id: "US-042"
            us_title: "Alta: de producto"
            us_points: 3
            us_priority: "Alta"
            us_file: "docs/plans/US-042-us.md"
            hu_source: "Jira PROJ-123"
            hu_type: "nueva funcionalidad"
            bdd: true
            phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
            profile: "generic-java"
            architecture_pattern: "generic"
            architecture_doc: "none"
            architecture_match: unknown
            project_context: false   # comentario
            ---
            # Contexto
            """;

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        kit = new KitRunner(project, Clock.systemUTC());
        kit.write(".claude/skills/implement-us/customizations/generic-java.json", "{}");
        kit.write("docs/plans/US-042-us.md", "# US");
    }

    @Test
    void aceptaUnoValido() throws IOException {
        write(VALID);
        kit.passes("contexto válido", "context", "US-042");
    }

    @Test
    void sinBddSeOmitenLasFasesUnoYSeis() throws IOException {
        write(
                VALID.replace("bdd: true", "bdd: false")
                        .replace("[0, 1, 2, 3, 4, 5, 6, 7, 8, 9]", "[0, 2, 3, 4, 5, 7, 8, 9]"));
        kit.passes("contexto válido", "context", "US-042");
    }

    @Test
    void avisaSiNoExiste() {
        kit.fails("US-042-context.md", "context", "US-042");
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                "us_points: 3 | puntos: 3 | falta la clave «us_points»",
                "us_points: 3 | us_points: true | «us_points» tiene un tipo inválido",
                "us_id: \"US-042\" | us_id: \"US-001\" | no coincide con US-042",
                "bdd: true | bdd: false | phases incluye las fases 1 o 6",
                "[0, 1, | [0, | phases no incluye las fases 1 y 6",
                "8, 9] | 8] | phases debe incluir la fase 9",
                "8, 9] | 8, 9, 12] | números entre 0 y 9",
                "generic-java | otro | el perfil «otro» no existe",
                "US-042-us.md | nada.md | us_file no existe",
                "unknown | quizás | architecture_match debe ser",
                "bdd: true | bdd | Línea inválida",
            })
    void informaCadaProblema(String before, String after, String problem) throws IOException {
        write(VALID.replace(before, after));
        kit.fails(problem, "context", "US-042");
    }

    @Test
    void exigeElEncabezado() throws IOException {
        write("# Contexto\n");
        kit.fails("no empieza con un encabezado", "context", "US-042");
        write("---\nus_id: \"US-042\"\n");
        kit.fails("no se cierra", "context", "US-042");
    }

    private void write(String text) throws IOException {
        kit.write("docs/plans/US-042-context.md", text);
    }
}
