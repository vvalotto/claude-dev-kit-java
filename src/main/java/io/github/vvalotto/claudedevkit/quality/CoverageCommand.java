package io.github.vvalotto.claudedevkit.quality;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.check.PlanFiles;
import io.github.vvalotto.claudedevkit.maven.JavaSource;
import io.github.vvalotto.claudedevkit.maven.MavenProject;
import java.io.PrintWriter;
import java.util.List;
import java.util.OptionalDouble;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Muestra qué líneas y ramas no ejercen los tests unitarios. No escribe el informe de calidad. */
@Command(
        name = "coverage",
        description = "Muestra qué no ejercen los tests unitarios de los archivos del plan.",
        mixinStandardHelpOptions = true)
public final class CoverageCommand implements Callable<Integer> {

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "US", description = "ID de la historia.")
    private String story;

    @Option(
            names = "--skip",
            paramLabel = "ARCHIVO",
            split = ",",
            description = "Archivos del plan que solo se prueban en la Fase 5.")
    private List<String> skipped = List.of();

    /** Constructor que usa picocli. */
    public CoverageCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        Thresholds thresholds = Thresholds.read(kit.project());
        Coverage coverage =
                Coverage.measureUnit(MavenProject.read(kit.project()), sources());
        PrintWriter out = spec.commandLine().getOut();
        coverage.gaps()
                .forEach(
                        (file, missing) -> {
                            out.println(file);
                            missing.forEach(line -> out.println("  " + line));
                        });
        OptionalDouble percent = coverage.percent();
        if (percent.isEmpty()) {
            out.println("✅ No hay código que ejecutar");
            return 0;
        }
        boolean enough = percent.getAsDouble() >= thresholds.minCoverage();
        out.println(
                "%s Cobertura de los tests unitarios: %s%% (mínimo %s%%)"
                        .formatted(
                                enough ? "✅" : "❌",
                                percent.getAsDouble(),
                                thresholds.minCoverage()));
        return enough ? 0 : 1;
    }

    private List<JavaSource> sources() {
        List<JavaSource> planned = PlanFiles.production(kit.project(), story);
        List<String> paths = planned.stream().map(JavaSource::path).toList();
        for (String path : skipped) {
            if (!paths.contains(path)) {
                throw new KitException("--skip nombra un archivo que no está en el plan: " + path);
            }
        }
        List<JavaSource> measured =
                planned.stream().filter(source -> !skipped.contains(source.path())).toList();
        if (measured.isEmpty()) {
            throw new KitException("--skip deja afuera todos los archivos del plan.");
        }
        return measured;
    }
}
