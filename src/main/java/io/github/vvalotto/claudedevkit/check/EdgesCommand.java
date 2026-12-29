package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.maven.MavenProject;
import io.github.vvalotto.claudedevkit.maven.MavenRun;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Muestra de qué dependen los archivos de una historia, para diseñar los tests de integración. */
@Command(
        name = "edges",
        description = "Muestra de qué dependen los archivos del plan (Fase 5).",
        mixinStandardHelpOptions = true)
public final class EdgesCommand implements Callable<Integer> {

    private static final Pattern INTEGRATION =
            Pattern.compile("(?ms)^## Integraci[oó]n[ \\t]*$(.*?)(?=^## |\\z)");

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "US", description = "ID de la historia.")
    private String story;

    @Option(
            names = "--check",
            description = "Exige una fila por dependencia en «## Integración» de test-design.md.")
    private boolean check;

    /** Constructor que usa picocli. */
    public EdgesCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        var sources = PlanFiles.production(kit.project(), story);
        MavenProject project = MavenProject.read(kit.project());
        MavenRun.require(project, List.of("compile"));
        Dependencies dependencies = Dependencies.read(project, sources);
        List<Edge> edges = new ArrayList<>();
        dependencies
                .own()
                .forEach((from, all) -> all.forEach(to -> edges.add(new Edge(from, to))));
        print(edges, dependencies);
        return check ? checkDesign(edges) : 0;
    }

    private void print(List<Edge> edges, Dependencies dependencies) {
        PrintWriter out = spec.commandLine().getOut();
        out.println("Dependencias entre archivos del proyecto:");
        edges.forEach(edge -> out.println("  " + edge));
        if (edges.isEmpty()) {
            out.println("  ninguna");
        }
        out.println();
        out.println("Bordes externos (bibliotecas y clases de Java con efectos):");
        dependencies
                .external()
                .forEach((file, all) -> out.println("  " + file + ": " + String.join(", ", all)));
        if (dependencies.external().isEmpty()) {
            out.println("  ninguno");
        }
        out.println();
    }

    private int checkDesign(List<Edge> edges) {
        String design = ProjectFiles.planning(story, "test-design");
        String text = new ProjectFiles(kit.project()).readPlanning(story, "test-design");
        String section =
                INTEGRATION
                        .matcher(text)
                        .results()
                        .map((MatchResult match) -> match.group(1))
                        .findFirst()
                        .orElse("");
        if (section.isBlank()) {
            throw new KitException("Falta la sección «## Integración» en " + design + ".");
        }
        Findings findings = new Findings();
        edges.stream()
                .filter(edge -> section.lines().noneMatch(edge::isIn))
                .forEach(edge -> findings.error("sin fila en «## Integración»: " + edge));
        return findings.print(
                spec.commandLine().getOut(), design, edges.size() + " dependencia(s) con su fila");
    }

    /** Dependencia entre dos archivos. */
    private record Edge(String from, String to) {

        /** Las rutas van entre acentos graves, así una no se confunde con el final de otra. */
        boolean isIn(String line) {
            return line.contains("`" + from + "`") && line.contains("`" + to + "`");
        }

        @Override
        public String toString() {
            return "`" + from + "` → `" + to + "`";
        }
    }
}
