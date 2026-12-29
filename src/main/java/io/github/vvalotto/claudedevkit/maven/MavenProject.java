package io.github.vvalotto.claudedevkit.maven;

import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.Xml;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;

/** Proyecto Maven de uno o de varios módulos, según sus {@code pom.xml}. */
public final class MavenProject {

    private static final String POM = "pom.xml";

    private final Path root;
    private final List<Module> modules;

    private MavenProject(Path root, List<Module> modules) {
        this.root = root;
        this.modules = modules;
    }

    /**
     * Lee el proyecto.
     *
     * @param root carpeta que tiene el {@code pom.xml} principal
     * @return el proyecto con todos sus módulos
     */
    public static MavenProject read(Path root) {
        if (!Files.isRegularFile(root.resolve(POM))) {
            throw new KitException("No hay un pom.xml en " + root.toAbsolutePath().normalize());
        }
        Path folder = root.normalize();
        List<Module> modules = new ArrayList<>();
        collect(folder, folder, modules);
        return new MavenProject(folder, List.copyOf(modules));
    }

    /**
     * Informa los módulos. El primero es siempre la raíz.
     *
     * @return los módulos, en el orden en que se declaran
     */
    public List<Module> modules() {
        return modules;
    }

    /**
     * Informa la carpeta principal.
     *
     * @return carpeta que tiene el {@code pom.xml} principal
     */
    public Path root() {
        return root;
    }

    /** Busca un módulo por su carpeta. */
    Module module(String path) {
        String wanted = path.replace('\\', '/').replaceAll("^\\./|/+$", "");
        return modules.stream()
                .filter(module -> module.path().equals(wanted))
                .findFirst()
                .orElseThrow(() -> new KitException("No existe el módulo «" + path + "»."));
    }

    private static void collect(Path root, Path folder, List<Module> modules) {
        Element pom = readPom(folder.resolve(POM));
        String path = root.relativize(folder).toString().replace('\\', '/');
        modules.add(new Module(path, folder, pom));
        for (Element list : Xml.children(pom, "modules")) {
            for (Element child : Xml.children(list, "module")) {
                collect(root, moduleFolder(folder, child.getTextContent().strip()), modules);
            }
        }
    }

    /** Maven acepta la carpeta del módulo o la ruta de su {@code pom.xml}. */
    private static Path moduleFolder(Path parent, String declared) {
        Path path = parent.resolve(declared).normalize();
        return Files.isRegularFile(path) ? path.getParent() : path;
    }

    private static Element readPom(Path pom) {
        try {
            return Xml.parse(Files.readString(pom), pom.toString());
        } catch (IOException error) {
            throw new KitException("No se pudo leer " + pom + ": " + error, error);
        }
    }

    /** Programa que ejecuta Maven: el del proyecto o, si no lo incluye, el del sistema. */
    Optional<List<String>> executable() {
        boolean windows = System.getProperty("os.name").startsWith("Windows");
        Path wrapper = root.resolve(windows ? "mvnw.cmd" : "mvnw").toAbsolutePath();
        if (Files.isRegularFile(wrapper)) {
            return Optional.of(
                    windows ? List.of(wrapper.toString()) : List.of("sh", wrapper.toString()));
        }
        return Programs.find(windows ? "mvn.cmd" : "mvn").map(path -> List.of(path.toString()));
    }
}
