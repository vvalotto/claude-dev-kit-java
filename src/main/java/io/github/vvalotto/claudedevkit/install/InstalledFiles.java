package io.github.vvalotto.claudedevkit.install;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Archivos del kit en la carpeta {@code .claude} de un proyecto.
 *
 * <p>Guarda la huella de cada archivo instalado. Así, al actualizar, distingue los que alguien
 * modificó y no toca nada que no haya instalado.
 */
public final class InstalledFiles {

    private static final String LIST = "lib/kit-files.txt";
    private static final String SEPARATOR = "  ";

    private final Path folder;
    private final SortedMap<String, String> hashes = new TreeMap<>();

    private InstalledFiles(Path folder) {
        this.folder = folder;
    }

    /** Instrucciones y plantillas del kit que alguien modificó o borró en este proyecto. */
    public static List<String> changedIn(Path project) {
        try {
            InstalledFiles installed = read(project.resolve(".claude"));
            SortedMap<String, String> changed = new TreeMap<>();
            for (String path : installed.hashes.keySet()) {
                boolean shared = !path.startsWith("lib/");
                if (shared && (installed.isMissing(path) || installed.isForeign(path, ""))) {
                    changed.put(path, "");
                }
            }
            return List.copyOf(changed.keySet());
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private boolean isMissing(String path) {
        return !Files.exists(folder.resolve(path));
    }

    static InstalledFiles read(Path folder) throws IOException {
        InstalledFiles installed = new InstalledFiles(folder);
        Path list = folder.resolve(LIST);
        if (Files.isRegularFile(list)) {
            for (String line : Files.readAllLines(list)) {
                String[] parts = line.split(SEPARATOR, 2);
                if (parts.length == 2) {
                    installed.hashes.put(parts[1], parts[0]);
                }
            }
        }
        return installed;
    }

    /** Archivos que ya existen, son distintos y no los dejó así el kit. */
    List<String> conflicts(Map<String, byte[]> files) throws IOException {
        SortedMap<String, String> conflicts = new TreeMap<>();
        for (Map.Entry<String, byte[]> file : files.entrySet()) {
            if (isForeign(file.getKey(), Hash.of(file.getValue()))) {
                conflicts.put(file.getKey(), "");
            }
        }
        return List.copyOf(conflicts.keySet());
    }

    /** Si el archivo existe y no es ni el nuevo ni el que instaló el kit. */
    boolean isForeign(String path, String newHash) throws IOException {
        Path file = folder.resolve(path);
        if (!Files.exists(file)) {
            return false;
        }
        String current = Hash.of(Files.readAllBytes(file));
        return !current.equals(newHash) && !current.equals(hashes.get(path));
    }

    /** Escribe los archivos y borra los que instaló una versión anterior y ya no existen. */
    void replace(Map<String, byte[]> files) throws IOException {
        for (Map.Entry<String, String> old : Map.copyOf(hashes).entrySet()) {
            if (!files.containsKey(old.getKey())) {
                if (!isForeign(old.getKey(), "")) {
                    Files.deleteIfExists(folder.resolve(old.getKey()));
                }
                hashes.remove(old.getKey());
            }
        }
        for (Map.Entry<String, byte[]> file : files.entrySet()) {
            write(file.getKey(), file.getValue());
            hashes.put(file.getKey(), Hash.of(file.getValue()));
        }
        StringBuilder list = new StringBuilder();
        hashes.forEach((path, hash) -> list.append(hash + SEPARATOR + path + "\n"));
        Files.writeString(folder.resolve(LIST), list);
    }

    /** Reemplaza el archivo entero: el programa puede estar corriendo desde uno de ellos. */
    private void write(String path, byte[] content) throws IOException {
        Path file = folder.resolve(path);
        Files.createDirectories(file.getParent());
        if (Files.exists(file) && Hash.of(Files.readAllBytes(file)).equals(Hash.of(content))) {
            return;
        }
        Files.deleteIfExists(file);
        Files.write(file, content);
    }
}
