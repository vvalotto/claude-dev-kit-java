package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.StoryId;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Verifica un perfil y su guía de diseño. */
@Command(
        name = "profile",
        description = "Verifica un perfil y su guía de diseño.",
        mixinStandardHelpOptions = true)
public final class ProfileCommand implements Callable<Integer> {

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "PERFIL", description = "Nombre del perfil.")
    private String name;

    /** Constructor que usa picocli. */
    public ProfileCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        Findings findings = Profile.check(kit.project(), StoryId.require(name));
        return findings.print(
                spec.commandLine().getOut(),
                "Perfil " + name,
                findings.warnings().isEmpty() ? "válido" : "válido, con avisos");
    }
}
