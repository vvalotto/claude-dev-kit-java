package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.maven.JavaSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Archivos que lista el plan de una historia. */
public final class PlanFiles {

    private PlanFiles() {}

    /**
     * Lee los archivos Java de producción del plan. Tienen que existir todos.
     *
     * @param project raíz del proyecto
     * @param story historia
     * @return los archivos, sin repetir y en el orden del plan
     */
    public static List<JavaSource> production(Path project, String story) {
        Plan plan = Plan.parse(new ProjectFiles(project).readPlanning(story, "plan"));
        List<JavaSource> sources =
                plan.tasks().stream()
                        .flatMap(task -> task.files().stream())
                        .map(JavaSource::of)
                        .flatMap(Optional::stream)
                        .distinct()
                        .toList();
        if (sources.isEmpty()) {
            throw new KitException("El plan no lista archivos Java de src/main/java.");
        }
        String missing =
                sources.stream()
                        .map(JavaSource::path)
                        .filter(path -> !Files.isRegularFile(project.resolve(path)))
                        .collect(Collectors.joining(", "));
        if (!missing.isEmpty()) {
            throw new KitException("El plan lista archivos que no existen: " + missing);
        }
        return sources;
    }
}
