package io.github.vvalotto.claudedevkit;

import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

/** Punto de entrada del programa. Cada verificación del kit es un subcomando. */
@Command(
        name = "kit",
        description = "Instala, mide y verifica el trabajo de los skills de Claude Dev Kit.",
        mixinStandardHelpOptions = true,
        versionProvider = Version.class,
        exitCodeListHeading = "%nCódigos de salida:%n",
        exitCodeList = {
            "0:La verificación pasó.",
            "1:La verificación encontró algo que corregir.",
            "2:Los argumentos no son válidos."
        })
public final class KitCommand implements Callable<Integer> {

    @Spec private CommandSpec spec;

    /**
     * Ejecuta el programa y termina con el código del comando.
     *
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        System.exit(new CommandLine(new KitCommand()).execute(args));
    }

    /** Sin subcomando no hay nada que verificar: muestra la ayuda y termina con error de uso. */
    @Override
    public Integer call() {
        spec.commandLine().usage(spec.commandLine().getErr());
        return CommandLine.ExitCode.USAGE;
    }
}
