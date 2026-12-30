package io.github.vvalotto.claudedevkit.install;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

/** Skills y plantillas que se copian al proyecto. Vienen dentro de {@code kit.jar}. */
final class Bundle {

    private static final String INSIDE = "/kit/";
    private static final List<String> FOLDERS = List.of("skills", "templates");

    private Bundle() {}

    /** Lee los archivos que trae el programa. La clave es la ruta desde {@code .claude}. */
    static SortedMap<String, byte[]> read() throws IOException {
        URI uri;
        try {
            uri = Bundle.class.getResource(INSIDE + FOLDERS.getFirst()).toURI();
        } catch (URISyntaxException error) {
            throw new KitException("No se pudo leer el contenido del kit.", error);
        }
        if (!"jar".equals(uri.getScheme())) {
            return read(Path.of(uri).getParent());
        }
        try (FileSystem jar = FileSystems.newFileSystem(uri, Map.of())) {
            return read(jar.getPath(INSIDE));
        }
    }

    /** Lee los archivos de una carpeta que contiene {@code skills} y {@code templates}. */
    static SortedMap<String, byte[]> read(Path root) throws IOException {
        SortedMap<String, byte[]> files = new TreeMap<>();
        for (String folder : FOLDERS) {
            if (Files.isDirectory(root.resolve(folder))) {
                try (Stream<Path> found = Files.walk(root.resolve(folder))) {
                    for (Path file : found.filter(Files::isRegularFile).toList()) {
                        String path = root.relativize(file).toString().replace('\\', '/');
                        files.put(path, Files.readAllBytes(file));
                    }
                }
            }
        }
        return files;
    }
}
