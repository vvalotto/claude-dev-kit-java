package io.github.vvalotto.claudedevkit.install;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Archivo {@code .claude/.gitignore}: lo que cada persona tiene en su copia y no comparte. */
final class IgnoredFiles {

    private static final List<String> LINES = List.of("lib/", "kit-local.md");

    private IgnoredFiles() {}

    /** Agrega las líneas que falten y conserva las demás. */
    static void write(Path folder) throws IOException {
        Path file = folder.resolve(".gitignore");
        List<String> current = Files.exists(file) ? Files.readAllLines(file) : List.of();
        List<String> missing = LINES.stream().filter(line -> !current.contains(line)).toList();
        if (!missing.isEmpty()) {
            Files.write(file, Stream.concat(current.stream(), missing.stream()).toList());
        }
    }
}
