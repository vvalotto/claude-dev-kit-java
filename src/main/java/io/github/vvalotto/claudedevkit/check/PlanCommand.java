package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitCommand;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Verifica el plan de una historia. */
@Command(
        name = "plan",
        description = "Verifica el plan de una historia (Fases 2 y 3).",
        mixinStandardHelpOptions = true)
public final class PlanCommand implements Callable<Integer> {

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
            names = "--complete",
            description = "Exige además las tareas marcadas y sus archivos creados.")
    private boolean complete;

    /** Constructor que usa picocli. */
    public PlanCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        Plan plan = Plan.parse(new ProjectFiles(kit.project()).readPlanning(story, "plan"));
        Findings findings = new Findings();
        findings.addAll(plan.problems(criteria));
        if (complete) {
            findings.addAll(plan.pending(kit.project()));
        }
        return findings.print(
                spec.commandLine().getOut(),
                ProjectFiles.planning(story, "plan"),
                "%d tarea(s) para %d criterio(s)%s"
                        .formatted(
                                plan.tasks().size(),
                                plan.criteria().size(),
                                complete ? ", todas implementadas" : ""));
    }
}
