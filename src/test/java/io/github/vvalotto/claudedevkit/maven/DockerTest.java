package io.github.vvalotto.claudedevkit.maven;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

class DockerTest {

    @TempDir private Path folder;

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void preguntaAlPrograma() throws IOException {
        assertTrue(Docker.isRunning(Optional.of(program("exit 0")), Optional.empty()));
        assertFalse(Docker.isRunning(Optional.of(program("exit 1")), Optional.of("tcp://x")));
    }

    @Test
    void sinProgramaMiraLaVariable() {
        assertTrue(Docker.isRunning(Optional.empty(), Optional.of("tcp://x")));
        assertFalse(Docker.isRunning(Optional.empty(), Optional.empty()));
    }

    @Test
    void unProgramaQueNoSePuedeEjecutarNoAlcanza() {
        assertFalse(
                Docker.isRunning(Optional.of(folder.resolve("no-existe")), Optional.empty()));
    }

    private Path program(String body) throws IOException {
        Path file = folder.resolve("docker");
        Files.writeString(file, "#!/bin/sh\n" + body + "\n");
        assertTrue(file.toFile().setExecutable(true));
        return file;
    }
}
