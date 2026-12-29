package io.github.vvalotto.claudedevkit.maven;

import io.github.vvalotto.claudedevkit.KitCommand;
import java.io.PrintWriter;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Ejecuta los tests del proyecto con Maven. */
@Command(
        name = "test",
        description = "Ejecuta los tests del proyecto con Maven (Fases 3 a 7).",
        mixinStandardHelpOptions = true)
public final class TestCommand implements Callable<Integer> {

    private static final int MAX_ERRORS = 15;

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(
            paramLabel = "GRUPO",
            description = "Qué ejecutar: ${COMPLETION-CANDIDATES}.")
    private Suite suite;

    @Option(
            names = "--module",
            paramLabel = "CARPETA",
            description = "Solo ese módulo. Compila también los que necesita.")
    private String module;

    @Option(
            names = "--class",
            paramLabel = "CLASE",
            split = ",",
            description = "Solo esas clases, por ejemplo ReservaTest o ReservaTest#seSolapa.")
    private List<String> classes = List.of();

    /** Constructor que usa picocli. */
    public TestCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        MavenProject project = MavenProject.read(kit.project());
        String folder = module == null ? "" : project.module(module).path();
        TestResults.clear(project, suite);
        MavenRun run = MavenRun.execute(project, suite.arguments(folder, classes));
        return report(run, TestResults.read(project, suite));
    }

    private int report(MavenRun run, TestResults results) {
        PrintWriter out = spec.commandLine().getOut();
        if (!run.compiled()) {
            out.println("❌ El código no compila. No cuenta como test en rojo.");
            run.errors(MAX_ERRORS).forEach(error -> out.println("   " + error));
            return 1;
        }
        results.failures().forEach(failure -> out.println("❌ " + failure));
        if (!results.failures().isEmpty()) {
            out.println();
            out.println(
                    results.failures().size()
                            + " de "
                            + results.total()
                            + " test(s) fallaron.");
            return 1;
        }
        if (run.exitCode() != 0) {
            out.println("❌ Maven falló, sin tests en rojo.");
            run.errors(MAX_ERRORS).forEach(error -> out.println("   " + error));
            return 1;
        }
        if (results.total() == 0) {
            out.println("❌ No se ejecutó ningún test.");
            return 1;
        }
        out.println(
                "✅ " + results.total() + " test(s) pasaron"
                        + (results.skipped() > 0 ? ", " + results.skipped() + " saltados" : ""));
        return 0;
    }
}
