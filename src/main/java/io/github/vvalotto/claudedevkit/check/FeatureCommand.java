package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitCommand;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Verifica el {@code .feature} de una historia. */
@Command(
        name = "feature",
        description = "Verifica el .feature de una historia (Fase 1).",
        mixinStandardHelpOptions = true)
public final class FeatureCommand implements Callable<Integer> {

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "US", description = "ID de la historia.")
    private String story;

    @Option(
            names = "--criteria",
            paramLabel = "N",
            description = "Cantidad de criterios de aceptación de la historia.")
    private Optional<Integer> criteria;

    @Option(
            names = "--manual",
            paramLabel = "N",
            split = ",",
            description = "Criterios que se verifican a mano, separados por comas.")
    private Set<Integer> manual = Set.of();

    /** Constructor que usa picocli. */
    public FeatureCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        Path file = new ProjectFiles(kit.project()).feature(story);
        Feature feature = Feature.parse(ProjectFiles.read(file));
        Findings findings = new Findings();
        findings.addAll(feature.problems(criteria, manual));
        return findings.print(
                spec.commandLine().getOut(),
                file.getFileName().toString(),
                "%d escenario(s) para %d criterio(s)"
                        .formatted(feature.scenarios().size(), feature.criteria().size()));
    }
}
