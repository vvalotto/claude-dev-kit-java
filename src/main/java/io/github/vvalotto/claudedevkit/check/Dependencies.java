package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.maven.JavaSource;
import io.github.vvalotto.claudedevkit.maven.MavenProject;
import io.github.vvalotto.claudedevkit.maven.Module;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.spi.ToolProvider;
import java.util.stream.Stream;

/** De qué depende cada archivo, según las clases compiladas que lee {@code jdeps}. */
final class Dependencies {

    /** Línea de jdeps: clase, clase de la que depende y dónde está. */
    private static final Pattern LINE = Pattern.compile("\\s+(\\S+)\\s+->\\s+(\\S+)\\s+(.+)");

    private static final String NOT_FOUND = "not found";

    /** Clases de Java que salen del programa: archivos, red, reloj, azar, procesos e hilos. */
    private static final Pattern EFFECT =
            Pattern.compile(
                    "java\\.(net|sql|rmi|nio\\.file|nio\\.channels)\\..*"
                            + "|javax\\.(sql|naming|net)\\..*"
                            + "|java\\.io\\.(File|PrintStream|Console|RandomAccess).*"
                            + "|java\\.time\\.(Clock|InstantSource)"
                            + "|java\\.util\\.(Random|Scanner|Timer)"
                            + "|java\\.util\\.concurrent\\.(Executor|CompletableFuture"
                            + "|ThreadLocalRandom).*"
                            + "|java\\.security\\.SecureRandom"
                            + "|java\\.lang\\.(System|Thread|Process|ProcessBuilder|Runtime)");

    private final MavenProject project;
    private final Map<String, Set<String>> own = new TreeMap<>();
    private final Map<String, Set<String>> external = new TreeMap<>();

    private Dependencies(MavenProject project) {
        this.project = project;
    }

    static Dependencies read(MavenProject project, List<JavaSource> sources) {
        Dependencies dependencies = new Dependencies(project);
        for (JavaSource source : sources) {
            if (!source.isDescriptor()) {
                dependencies.read(source);
            }
        }
        return dependencies;
    }

    /** Archivos del proyecto que usa cada archivo. */
    Map<String, Set<String>> own() {
        return own;
    }

    /** Bibliotecas y clases con efectos que usa cada archivo. */
    Map<String, Set<String>> external() {
        return external;
    }

    private void read(JavaSource source) {
        for (String line : jdeps(compiled(source)).lines().toList()) {
            Matcher match = LINE.matcher(line);
            if (match.matches()) {
                add(source, match.group(2), match.group(3).strip());
            }
        }
    }

    private void add(JavaSource source, String target, String location) {
        String type = target.replaceFirst("\\$.*", "").replace('.', '/');
        Optional<String> file = find(type);
        if (file.isPresent()) {
            if (!file.get().equals(source.path())) {
                own.computeIfAbsent(source.path(), key -> new TreeSet<>()).add(file.get());
            }
        } else if (isExternal(target, location) && !type.equals(source.type())) {
            String name = NOT_FOUND.equals(location) ? packageOf(target) : target;
            external.computeIfAbsent(source.path(), key -> new TreeSet<>()).add(name);
        }
    }

    private static boolean isExternal(String target, String location) {
        return NOT_FOUND.equals(location) || EFFECT.matcher(target).matches();
    }

    private static String packageOf(String type) {
        int end = type.lastIndexOf('.');
        return end < 0 ? type : type.substring(0, end);
    }

    /** Busca el archivo de una clase en todos los módulos. */
    private Optional<String> find(String type) {
        return project.modules().stream()
                .map(Module::path)
                .map(module -> JavaSource.in(module, type).path())
                .filter(path -> Files.isRegularFile(project.root().resolve(path)))
                .findFirst();
    }

    /** La clase del archivo y las que tiene adentro. */
    private List<String> compiled(JavaSource source) {
        Path folder = source.classes(project.root());
        List<String> classes = new ArrayList<>();
        if (Files.isDirectory(folder)) {
            try (Stream<Path> files = Files.list(folder)) {
                files.filter(file -> belongs(file, source))
                        .map(Path::toString)
                        .sorted()
                        .forEach(classes::add);
            } catch (IOException error) {
                throw new KitException("No se pudo leer " + folder + ": " + error, error);
            }
        }
        if (classes.isEmpty()) {
            throw new KitException("Maven no compiló " + source.path() + ".");
        }
        return classes;
    }

    private static boolean belongs(Path file, JavaSource source) {
        String name = file.getFileName().toString();
        return name.equals(source.name() + ".class")
                || name.startsWith(source.name() + "$") && name.endsWith(".class");
    }

    private static String jdeps(List<String> classes) {
        ToolProvider tool =
                ToolProvider.findFirst("jdeps")
                        .orElseThrow(
                                () ->
                                        new KitException(
                                                "Falta jdeps: hace falta un JDK, no solo un JRE."));
        List<String> arguments = new ArrayList<>(List.of("-v", "-filter:none"));
        arguments.addAll(classes);
        StringWriter out = new StringWriter();
        PrintWriter writer = new PrintWriter(out);
        int code = tool.run(writer, writer, arguments.toArray(String[]::new));
        if (code != 0) {
            throw new KitException("jdeps falló: " + out.toString().strip());
        }
        return out.toString();
    }
}
