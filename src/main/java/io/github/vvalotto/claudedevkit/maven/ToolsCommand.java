package io.github.vvalotto.claudedevkit.maven;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.install.InstalledFiles;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Predicate;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Comprueba que el proyecto tiene lo que necesitan las fases. */
@Command(
        name = "tools",
        description = "Comprueba las herramientas que necesitan las fases (Fase 0).",
        mixinStandardHelpOptions = true)
public final class ToolsCommand implements Callable<Integer> {

    private static final int MIN_JAVA = 21;
    private static final String CODEGUARD = ".claude/lib/codeguard.jar";
    private static final String PERSONAL = ".claude/kit-local.md";
    private static final List<String> JUNIT =
            List.of(
                    "junit-jupiter",
                    "junit-jupiter-api",
                    "spring-boot-starter-test",
                    "spring-boot-starter-webmvc-test",
                    "spring-boot-starter-data-jpa-test");

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Option(names = "--bdd", description = "Exige también Cucumber.")
    private boolean bdd;

    private int missing;

    /** Constructor que usa picocli. */
    public ToolsCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        MavenProject project = MavenProject.read(kit.project());
        int java = Runtime.version().feature();
        require("Java " + java, java >= MIN_JAVA, "hace falta Java " + MIN_JAVA + " o posterior");
        require("Maven", project.executable().isPresent(), "agregá mvnw al proyecto");
        require(
                "CodeGuard",
                Files.isRegularFile(kit.project().resolve(CODEGUARD)),
                "falta " + CODEGUARD);
        requireDependency(project, "JUnit", JUNIT);
        requirePlugin(project, "JaCoCo", "jacoco-maven-plugin");
        requirePlugin(project, "Failsafe", "maven-failsafe-plugin");
        ArchitectureTest.requiredBy(kit.project())
                .ifPresent(name -> requireArchitectureTest(project, name));
        if (bdd) {
            requireDependency(project, "Cucumber", List.of("cucumber-junit-platform-engine"));
        }
        if (Programs.find("git").or(() -> Programs.find("git.exe")).isEmpty()) {
            out().println("⚠️  git — no se encontró");
        }
        personalCopy();
        return finish(project);
    }

    /** Lo que esta copia tiene distinto del resto del equipo. No impide seguir. */
    private void personalCopy() {
        if (Files.isRegularFile(kit.project().resolve(PERSONAL))) {
            out().println("ℹ️  Hay ajustes personales en " + PERSONAL);
        }
        List<String> changed = InstalledFiles.changedIn(kit.project());
        if (!changed.isEmpty()) {
            out().println("⚠️  Archivos del kit cambiados en esta copia:");
            changed.forEach(path -> out().println("     .claude/" + path));
            out().println("   Si es un gusto personal, va en " + PERSONAL + ".");
        }
    }

    private int finish(MavenProject project) {
        out().println();
        if (missing > 0) {
            out().println("Faltan " + missing + " herramienta(s).");
            return 1;
        }
        int modules = project.modules().size();
        out().println("Entorno listo" + (modules > 1 ? ": " + modules + " pom.xml." : "."));
        return 0;
    }

    private void requirePlugin(MavenProject project, String name, String artifact) {
        require(
                name,
                anyModule(project, module -> module.declaresPlugin(artifact)),
                "ningún pom.xml declara el plugin " + artifact);
    }

    private void requireDependency(MavenProject project, String name, List<String> artifacts) {
        require(
                name,
                anyModule(
                        project,
                        module -> artifacts.stream().anyMatch(module::declaresDependency)),
                "ningún pom.xml declara la dependencia " + artifacts.getFirst());
    }

    private void requireArchitectureTest(MavenProject project, String name) {
        requireDependency(project, "ArchUnit", List.of("archunit-junit6", "archunit-junit5"));
        require(
                name,
                anyModule(project, module -> ArchitectureTest.existsIn(module, name)),
                "ningún módulo tiene " + name + ".java, el test de las capas");
    }

    private void require(String name, boolean present, String problem) {
        if (present) {
            out().println("✅ " + name);
        } else {
            missing++;
            out().println("❌ " + name + " — " + problem);
        }
    }

    private PrintWriter out() {
        return spec.commandLine().getOut();
    }

    private static boolean anyModule(MavenProject project, Predicate<Module> condition) {
        return project.modules().stream().anyMatch(condition);
    }
}
