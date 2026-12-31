package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.StoryId;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Dónde está cada artefacto, en proyectos de uno o de varios módulos. */
final class ProjectFiles {

    private static final Path FEATURES = Path.of("src", "test", "resources", "features");
    private static final Path RESULTS = Path.of("target", "bdd-results.xml");
    private static final Set<String> SKIPPED = Set.of("target", "node_modules");
    private static final Pattern VARIABLE = Pattern.compile("\\{[^}]*}");

    private final Path project;

    ProjectFiles(Path project) {
        this.project = project;
    }

    Path resolve(String path) {
        return project.resolve(path);
    }

    /** Lee un artefacto de {@code docs/plans} de una historia. */
    String readPlanning(String story, String kind) {
        return read(project.resolve(planning(story, kind)));
    }

    static String planning(String story, String kind) {
        return "docs/plans/" + StoryId.require(story) + "-" + kind + ".md";
    }

    /** El único archivo {@code .feature} de una historia, en el módulo que sea. */
    Path feature(String story) {
        String prefix = StoryId.require(story) + "-";
        List<Path> found = findFeatures(prefix);
        String expected = FEATURES + "/" + prefix + "*.feature";
        if (found.isEmpty()) {
            throw new KitException("No existe " + expected + " en ningún módulo.");
        }
        if (found.size() > 1) {
            String names =
                    found.stream()
                            .map(file -> project.relativize(file).toString())
                            .collect(Collectors.joining(", "));
            throw new KitException("Hay más de un " + expected + ": " + names);
        }
        return found.getFirst();
    }

    /**
     * Si algún módulo tiene una carpeta como la que describe una ruta con variables.
     *
     * @param template por ejemplo {@code src/main/java/{paquete}/domain/}
     */
    boolean hasFolder(String template) {
        String path = template.replace('\\', '/').replaceAll("^\\{modulo}/|/+$", "");
        String fixed =
                VARIABLE.splitAsStream(path + "/")
                        .map(Pattern::quote)
                        .collect(Collectors.joining(".+"));
        Pattern pattern = Pattern.compile("(.+/)?" + fixed);
        List<Path> found = new ArrayList<>();
        walk(
                new SimpleFileVisitor<>() {
                    @Override
                    public FileVisitResult preVisitDirectory(
                            Path folder, BasicFileAttributes attributes) {
                        if (isSkipped(folder)) {
                            return FileVisitResult.SKIP_SUBTREE;
                        }
                        String name = project.relativize(folder).toString().replace('\\', '/');
                        if (pattern.matcher(name + "/").matches()) {
                            found.add(folder);
                            return FileVisitResult.TERMINATE;
                        }
                        return FileVisitResult.CONTINUE;
                    }
                });
        return !found.isEmpty();
    }

    /** Resultado de Cucumber del módulo al que pertenece un {@code .feature}. */
    static Path bddResults(Path feature) {
        Path module = feature.getParent();
        for (int level = 0; level < FEATURES.getNameCount(); level++) {
            module = module.getParent();
        }
        return module.resolve(RESULTS);
    }

    /** Contenido de una sección {@code ## Título} de un archivo Markdown; vacío si no está. */
    static String section(String text, String title) {
        return Pattern.compile("(?ms)^## " + Pattern.quote(title) + "[ \\t]*$(.*?)(?=^## |\\z)")
                .matcher(text)
                .results()
                .map(match -> match.group(1))
                .findFirst()
                .orElse("");
    }

    static String read(Path file) {
        if (!Files.isRegularFile(file)) {
            throw new KitException("No existe " + file + ".");
        }
        try {
            return Files.readString(file);
        } catch (IOException error) {
            throw new KitException("No se pudo leer " + file + ": " + error, error);
        }
    }

    private List<Path> findFeatures(String prefix) {
        List<Path> found = new ArrayList<>();
        walk(
                new SimpleFileVisitor<>() {
                    @Override
                    public FileVisitResult preVisitDirectory(
                            Path folder, BasicFileAttributes attributes) {
                        return isSkipped(folder)
                                ? FileVisitResult.SKIP_SUBTREE
                                : FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFile(
                            Path file, BasicFileAttributes attributes) {
                        String name = file.getFileName().toString();
                        if (file.getParent().endsWith(FEATURES)
                                && name.startsWith(prefix)
                                && name.endsWith(".feature")) {
                            found.add(file);
                        }
                        return FileVisitResult.CONTINUE;
                    }
                });
        found.sort(null);
        return found;
    }

    private void walk(SimpleFileVisitor<Path> visitor) {
        try {
            Files.walkFileTree(project, visitor);
        } catch (IOException error) {
            throw new KitException("No se pudo recorrer " + project + ": " + error, error);
        }
    }

    private boolean isSkipped(Path folder) {
        String name = folder.getFileName() == null ? "" : folder.getFileName().toString();
        return !folder.equals(project) && (name.startsWith(".") || SKIPPED.contains(name));
    }
}
