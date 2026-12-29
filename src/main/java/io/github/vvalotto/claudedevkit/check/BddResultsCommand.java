package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.KitException;
import java.nio.file.Files;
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

/** Verifica que los escenarios de una historia se ejecutaron y pasaron. */
@Command(
        name = "bdd-results",
        description = "Verifica que los escenarios se ejecutaron y pasaron (Fase 6).",
        mixinStandardHelpOptions = true)
public final class BddResultsCommand implements Callable<Integer> {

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

    @Option(
            names = "--junit",
            paramLabel = "ARCHIVO",
            description = "Por defecto, target/bdd-results.xml del módulo.")
    private Path junit;

    /** Constructor que usa picocli. */
    public BddResultsCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        Path file = new ProjectFiles(kit.project()).feature(story);
        Path results =
                junit == null ? ProjectFiles.bddResults(file) : kit.project().resolve(junit);
        if (!Files.isRegularFile(results)) {
            throw new KitException("No existe " + results + ": primero ejecutá los escenarios.");
        }
        Feature feature = Feature.parse(ProjectFiles.read(file));
        Findings findings = new Findings();
        findings.addAll(feature.problems(criteria, manual));
        BddResults executed = BddResults.parse(ProjectFiles.read(results), results.toString());
        findings.addAll(executed.problems(feature));
        return findings.print(
                spec.commandLine().getOut(),
                file.getFileName().toString(),
                feature.scenarios().size() + " escenario(s) ejecutados y pasando");
    }
}
