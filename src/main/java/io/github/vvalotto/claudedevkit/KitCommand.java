package io.github.vvalotto.claudedevkit;

import io.github.vvalotto.claudedevkit.check.BddResultsCommand;
import io.github.vvalotto.claudedevkit.check.ContextCommand;
import io.github.vvalotto.claudedevkit.check.EdgesCommand;
import io.github.vvalotto.claudedevkit.check.FeatureCommand;
import io.github.vvalotto.claudedevkit.check.PlanCommand;
import io.github.vvalotto.claudedevkit.check.ProfileCommand;
import io.github.vvalotto.claudedevkit.install.InstallCommand;
import io.github.vvalotto.claudedevkit.maven.TestCommand;
import io.github.vvalotto.claudedevkit.maven.ToolsCommand;
import io.github.vvalotto.claudedevkit.quality.CoverageCommand;
import io.github.vvalotto.claudedevkit.quality.DocsCommand;
import io.github.vvalotto.claudedevkit.quality.QualityCommand;
import io.github.vvalotto.claudedevkit.report.ReportCommand;
import io.github.vvalotto.claudedevkit.tracking.TrackCommand;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;
import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

/** Punto de entrada del programa. Cada verificación del kit es un subcomando. */
@Command(
        name = "kit",
        description = "Instala, mide y verifica el trabajo de los skills de Claude Dev Kit.",
        mixinStandardHelpOptions = true,
        versionProvider = Version.class,
        subcommands = {
            InstallCommand.class,
            ToolsCommand.class,
            ContextCommand.class,
            FeatureCommand.class,
            PlanCommand.class,
            TestCommand.class,
            EdgesCommand.class,
            BddResultsCommand.class,
            CoverageCommand.class,
            QualityCommand.class,
            DocsCommand.class,
            ReportCommand.class,
            ProfileCommand.class,
            TrackCommand.class
        },
        exitCodeListHeading = "%nCódigos de salida:%n",
        exitCodeList = {
            "0:La verificación pasó.",
            "1:La verificación encontró algo que corregir.",
            "2:Los argumentos no son válidos."
        })
public final class KitCommand implements Callable<Integer> {

    /** Lo que Java pone en lugar de un carácter que no pudo leer. */
    private static final char UNREADABLE = '\uFFFD';

    private final Clock clock;

    @Option(
            names = "--project",
            paramLabel = "DIR",
            defaultValue = ".",
            description = "Carpeta raíz del proyecto (por defecto, la actual).")
    private Path project;

    @Spec private CommandSpec spec;

    private KitCommand(Clock clock) {
        this.clock = clock;
    }

    /**
     * Ejecuta el programa y termina con el código del comando.
     *
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        CommandLine command =
                commandLine(Clock.systemUTC())
                        .setOut(utf8(FileDescriptor.out))
                        .setErr(utf8(FileDescriptor.err));
        System.exit(execute(command, args));
    }

    /**
     * Ejecuta un comando, salvo que Java haya perdido los acentos de los argumentos. Pasa en Linux
     * cuando el idioma del sistema no es UTF-8, y guardaría textos dañados.
     */
    static int execute(CommandLine command, String... args) {
        if (Arrays.stream(args).anyMatch(arg -> arg.indexOf(UNREADABLE) >= 0)) {
            command.getErr()
                    .println(
                            "❌ El sistema no usa UTF-8 y se pierden los acentos."
                                    + " Anteponé LC_ALL=C.UTF-8 al comando.");
            return CommandLine.ExitCode.USAGE;
        }
        return command.execute(args);
    }

    /**
     * Arma la línea de comandos.
     *
     * @param clock reloj que usan los comandos
     * @return la línea de comandos lista para ejecutar
     */
    public static CommandLine commandLine(Clock clock) {
        return new CommandLine(new KitCommand(clock))
                .setCaseInsensitiveEnumValuesAllowed(true)
                .setExecutionExceptionHandler(KitCommand::report);
    }

    /** Sin subcomando no hay nada que verificar: muestra la ayuda y termina con error de uso. */
    @Override
    public Integer call() {
        return usage(spec);
    }

    /**
     * Muestra la ayuda de un comando al que le falta el subcomando.
     *
     * @param spec comando invocado
     * @return el código de salida de un error de uso
     */
    public static int usage(CommandSpec spec) {
        spec.commandLine().usage(spec.commandLine().getErr());
        return CommandLine.ExitCode.USAGE;
    }

    /**
     * Informa la raíz del proyecto.
     *
     * @return carpeta sobre la que trabajan los comandos
     */
    public Path project() {
        return project;
    }

    /**
     * Informa el reloj.
     *
     * @return reloj que usan los comandos
     */
    public Clock clock() {
        return clock;
    }

    private static int report(Exception error, CommandLine command, CommandLine.ParseResult parsed)
            throws Exception {
        if (error instanceof KitException) {
            command.getErr().println("❌ " + error.getMessage());
            return CommandLine.ExitCode.SOFTWARE;
        }
        if (error instanceof IOException) {
            command.getErr().println("❌ No se pudo leer o escribir un archivo: " + error);
            return CommandLine.ExitCode.SOFTWARE;
        }
        throw error;
    }

    /** La salida la lee Claude: va siempre en UTF-8, sin depender del idioma del sistema. */
    private static PrintWriter utf8(FileDescriptor descriptor) {
        return new PrintWriter(new FileOutputStream(descriptor), true, StandardCharsets.UTF_8);
    }
}
