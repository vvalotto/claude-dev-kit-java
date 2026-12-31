package io.github.vvalotto.claudedevkit.install;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.Version;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Instala el kit en un proyecto, o actualiza el que ya tiene. */
@Command(
        name = "install",
        description = "Instala o actualiza el kit en la carpeta .claude del proyecto.",
        mixinStandardHelpOptions = true)
public final class InstallCommand implements Callable<Integer> {

    private static final String KIT_JAR = "lib/kit.jar";
    private static final String CODEGUARD = "lib/codeguard.jar";
    private static final String LAUNCHER = "kit";

    /** Sin UTF-8, Java pierde los acentos. Quien clona un proyecto puede no tener el programa. */
    private static final String SCRIPT =
            """
            #!/bin/sh
            jar="$(dirname "$0")/lib/kit.jar"
            if [ ! -f "$jar" ]; then
              echo "❌ Falta el programa del kit en este proyecto. Para instalarlo, descargá kit.jar de" >&2
              echo "   https://github.com/vvalotto/claude-dev-kit-java/releases/latest" >&2
              echo "   y ejecutá en la raíz del proyecto: java -jar ruta/a/kit.jar install" >&2
              exit 1
            fi
            LC_ALL=C.UTF-8 exec java -jar "$jar" "$@"
            """;

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Option(names = "--profile", paramLabel = "PERFIL", description = "Perfil del proyecto.")
    private String profile;

    @Option(
            names = "--modules",
            paramLabel = "DIVISION",
            description = "Cómo se divide el proyecto en módulos, según el perfil.")
    private String modules;

    @Option(
            names = "--codeguard",
            paramLabel = "ARCHIVO",
            description = "Usa este codeguard.jar en lugar de descargarlo.")
    private Path codeGuard;

    @Option(
            names = "--force",
            description = "Reemplaza también los archivos del kit que alguien modificó.")
    private boolean force;

    @Option(names = "--dry-run", description = "Muestra qué haría, sin cambiar nada.")
    private boolean dryRun;

    @Option(
            names = "--source",
            hidden = true,
            description = "Carpeta con skills y templates, para probar cambios del kit.")
    private Path source;

    private Questions questions;

    /** Constructor que usa picocli. */
    public InstallCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() throws IOException {
        if (!Files.isDirectory(kit.project())) {
            throw new KitException("No existe la carpeta " + kit.project() + ".");
        }
        questions = new Questions(out());
        Path folder = kit.project().resolve(".claude");
        SortedMap<String, byte[]> files = source == null ? Bundle.read() : Bundle.read(source);
        ProjectConfig config = ProjectConfig.read(folder);
        Map<String, byte[]> known = new TreeMap<>(Bundle.read(folder));
        known.putAll(files);
        Offer offer = chooseProfile(Offer.in(known), config);
        Choice layout = chooseLayout(offer, config);

        files.put(LAUNCHER, SCRIPT.getBytes(StandardCharsets.UTF_8));
        addProgram(files);
        InstalledFiles installed = InstalledFiles.read(folder);
        List<String> conflicts = installed.conflicts(files);
        if (!conflicts.isEmpty() && !force) {
            conflicts.forEach(path -> out().println("❌ .claude/" + path));
            throw new KitException(conflicts.size() + problem(config));
        }
        if (dryRun) {
            files.keySet().forEach(path -> out().println(".claude/" + path));
            out().println(".claude/" + CODEGUARD);
            out().println("No se cambió nada: es una prueba.");
            return 0;
        }
        addCodeGuard(files, installed, folder);
        Files.createDirectories(folder);
        installed.replace(files);
        IgnoredFiles.write(folder);
        makeExecutable(folder.resolve(LAUNCHER));
        config.write(Version.number(), kit.clock().instant(), offer, layout);
        boolean guide = ProjectGuide.create(kit.project(), offer, layout);
        summary(offer, layout, guide);
        return 0;
    }

    /** Con otra versión del kit, los archivos difieren aunque nadie los haya cambiado. */
    private static String problem(ProjectConfig config) {
        String current = config.version();
        String mine = Version.number();
        if (current != null && !current.equals(mine)) {
            return " archivo(s) son distintos: el proyecto usa el kit %s y este es el %s."
                            .formatted(current, mine)
                    + " No se instaló nada. Usá kit.jar "
                    + current
                    + " o, para cambiar la versión del proyecto: --force";
        }
        return " archivo(s) tienen cambios que no son del kit. No se instaló nada."
                + " Para reemplazarlos: --force";
    }

    /** Ofrece también los perfiles propios. Al actualizar se mantiene el actual. */
    private Offer chooseProfile(List<Offer> offers, ProjectConfig config) throws IOException {
        if (offers.isEmpty()) {
            throw new KitException("Esta versión del kit todavía no trae perfiles.");
        }
        Choice chosen =
                questions.choose(
                                "¿Qué perfil usa el proyecto?",
                                "--profile",
                                profile == null ? config.profile() : profile,
                                offers.stream().map(Offer::profile).toList());
        return offers.stream()
                .filter(offer -> offer.profile().id().equals(chosen.id()))
                .findFirst()
                .orElseThrow();
    }

    private Choice chooseLayout(Offer offer, ProjectConfig config) throws IOException {
        if (offer.layouts().isEmpty()) {
            if (modules != null) {
                throw new KitException(
                        "El perfil " + offer.profile().id() + " no define divisiones en módulos.");
            }
            return null;
        }
        boolean sameProfile = offer.profile().id().equals(config.profile());
        String known = sameProfile ? config.layout() : null;
        return questions.choose(
                        "¿Cómo se divide el proyecto en módulos?",
                        "--modules",
                        modules == null ? known : modules,
                        offer.layouts());
    }

    private void addProgram(Map<String, byte[]> files) throws IOException {
        try {
            Path program =
                    Path.of(
                            InstallCommand.class
                                    .getProtectionDomain()
                                    .getCodeSource()
                                    .getLocation()
                                    .toURI());
            if (Files.isRegularFile(program)) {
                files.put(KIT_JAR, Files.readAllBytes(program));
            } else {
                out().println("⚠️  sin " + KIT_JAR + ": el programa no se ejecutó desde un JAR");
            }
        } catch (URISyntaxException error) {
            throw new KitException("No se encontró kit.jar.", error);
        }
    }

    /** Se descarga antes de escribir nada: si falla, el proyecto queda como estaba. */
    private void addCodeGuard(
            Map<String, byte[]> files, InstalledFiles installed, Path folder)
            throws IOException {
        Path current = folder.resolve(CODEGUARD);
        if (codeGuard != null) {
            if (!Files.isRegularFile(codeGuard)) {
                throw new KitException("No existe " + codeGuard + ".");
            }
            files.put(CODEGUARD, Files.readAllBytes(codeGuard));
            return;
        }
        String supported = CodeGuardJar.SUPPORTED.hash();
        if (!force && installed.isForeign(CODEGUARD, supported)) {
            out().println("⚠️  se conserva " + CODEGUARD + ", que no es el que instala el kit");
            return;
        }
        boolean ready =
                Files.isRegularFile(current)
                        && Hash.of(Files.readAllBytes(current)).equals(supported);
        if (ready) {
            files.put(CODEGUARD, Files.readAllBytes(current));
        } else {
            out().println("Descargando CodeGuard…");
            out().flush();
            files.put(CODEGUARD, CodeGuardJar.SUPPORTED.download());
        }
    }

    private static void makeExecutable(Path launcher) throws IOException {
        if (launcher.getFileSystem().supportedFileAttributeViews().contains("posix")) {
            Files.setPosixFilePermissions(launcher, PosixFilePermissions.fromString("rwxr-xr-x"));
        }
    }

    private void summary(Offer offer, Choice layout, boolean guide) {
        out().println("✅ Kit instalado en .claude");
        out().println("   Perfil: " + offer.profile().title());
        if (layout != null) {
            out().println("   Módulos: " + layout.title());
        }
        if (guide) {
            out().println("   Se creó CLAUDE.md");
        }
        if (!Files.isRegularFile(kit.project().resolve("pom.xml"))) {
            out().println("⚠️  el proyecto todavía no tiene pom.xml");
        }
        out().println("Para comprobar las herramientas: .claude/kit tools");
    }

    private PrintWriter out() {
        return spec.commandLine().getOut();
    }
}
