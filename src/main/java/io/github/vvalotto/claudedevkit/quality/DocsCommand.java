package io.github.vvalotto.claudedevkit.quality;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.check.PlanFiles;
import io.github.vvalotto.claudedevkit.maven.JavaSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Verifica la documentación de una historia: el Javadoc de lo público y el CHANGELOG. */
@Command(
        name = "docs",
        description = "Verifica el Javadoc de los archivos del plan y el CHANGELOG (Fase 8).",
        mixinStandardHelpOptions = true)
public final class DocsCommand implements Callable<Integer> {

    private static final String CHANGELOG = "CHANGELOG.md";

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "US", description = "ID de la historia.")
    private String story;

    /** Constructor que usa picocli. */
    public DocsCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() throws IOException {
        List<JavaSource> sources = PlanFiles.production(kit.project(), story);
        Findings findings = new Findings();
        CodeGuard codeGuard = CodeGuard.run(kit.project(), sources);
        codeGuard.checkComplete(sources.size(), findings);
        codeGuard.checkJavadoc(findings);
        Path changelog = kit.project().resolve(CHANGELOG);
        if (!Files.isRegularFile(changelog)) {
            findings.fail(Metric.CODEGUARD, "no existe " + CHANGELOG);
        } else if (!mentions(Files.readString(changelog))) {
            findings.fail(Metric.CODEGUARD, CHANGELOG + " no nombra a " + story);
        }
        return print(findings, sources.size());
    }

    private int print(Findings findings, int files) {
        PrintWriter out = spec.commandLine().getOut();
        List<String> problems =
                findings.failures().values().stream().flatMap(List::stream).toList();
        problems.forEach(problem -> out.println("❌ " + problem));
        findings.warnings().forEach(warning -> out.println("⚠️  " + warning));
        if (problems.isEmpty()) {
            out.println("✅ " + files + " archivo(s) documentados y " + story + " en " + CHANGELOG);
            return 0;
        }
        out.println();
        out.println(problems.size() + " problema(s) de documentación.");
        return 1;
    }

    /** US-4 no cuenta como US-42. */
    private boolean mentions(String text) {
        String id = Pattern.quote(story);
        return Pattern.compile("(?<![\\w-])" + id + "(?![\\w-])").matcher(text).find();
    }
}
