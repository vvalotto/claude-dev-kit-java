package io.github.vvalotto.claudedevkit.quality;

import static org.junit.jupiter.api.Assertions.assertFalse;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DocsCommandTest {

    private static final String REPORT =
            """
            {"summary": {"total_files": %d, "complete": true, "checks_skipped": [%s]},
             "results": [%s]}
            """;
    private static final String ISSUE =
            """
            {"check": "%s", "severity": "warning", "message": "Falta", "file": "R.java",
             "line": 3}""";

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        kit = new KitRunner(project, Clock.systemUTC());
        FakeCodeGuard.install(project.resolve(".claude/lib/codeguard.jar"));
        kit.write("src/main/java/r/R.java", "package r; class R {}");
        kit.write("docs/plans/US-4-plan.md", "- [x] T1 — R\n  - `src/main/java/r/R.java`\n");
        kit.write("CHANGELOG.md", "## [Sin publicar]\n- [US-4] Reservar una sala\n");
        kit.write(FakeCodeGuard.ANSWER, REPORT.formatted(1, "", ""));
    }

    @Test
    void pasaSiEstaTodoDocumentado() {
        kit.passes("1 archivo(s) documentados y US-4 en CHANGELOG.md", "docs", "US-4");
    }

    @Test
    void exigeSoloElJavadoc() throws IOException {
        String issues = ISSUE.formatted("javadoc") + "," + ISSUE.formatted("style");
        kit.write(FakeCodeGuard.ANSWER, REPORT.formatted(1, "", issues));
        kit.fails("❌ javadoc R.java:3 — Falta", "docs", "US-4");
        assertFalse(kit.out().contains("style"), kit.out());
    }

    @Test
    void avisaSiElJavadocEstaDesactivado() throws IOException {
        kit.write(FakeCodeGuard.ANSWER, REPORT.formatted(1, "\"javadoc\"", ""));
        kit.passes("está desactivado", "docs", "US-4");
    }

    @Test
    void rechazaUnAnalisisIncompleto() throws IOException {
        kit.write(FakeCodeGuard.ANSWER, REPORT.formatted(0, "", ""));
        kit.fails("analizó 0 de 1", "docs", "US-4");
    }

    @Test
    void elChangelogNombraEsaHistoria() throws IOException {
        kit.write("CHANGELOG.md", "- [US-42] Otra\n- [X-US-4] Otra\n");
        kit.fails("CHANGELOG.md no nombra a US-4", "docs", "US-4");
        Files.delete(project.resolve("CHANGELOG.md"));
        kit.fails("no existe CHANGELOG.md", "docs", "US-4");
    }
}
