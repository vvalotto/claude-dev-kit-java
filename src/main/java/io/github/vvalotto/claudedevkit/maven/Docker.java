package io.github.vvalotto.claudedevkit.maven;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/** Docker, que hace falta para los tests con Testcontainers. */
final class Docker {

    private static final int SECONDS = 20;

    private Docker() {}

    /** Dice si está en funcionamiento. */
    static boolean isRunning() {
        return isRunning(
                Programs.find("docker").or(() -> Programs.find("docker.exe")),
                Optional.ofNullable(System.getenv("DOCKER_HOST")));
    }

    /**
     * Le pregunta al programa. Sin él, alcanza con que una variable indique dónde está Docker.
     *
     * @param program el programa «docker», si está instalado
     * @param host valor de DOCKER_HOST, si está definida
     */
    static boolean isRunning(Optional<Path> program, Optional<String> host) {
        return program.map(Docker::answers).orElse(host.isPresent());
    }

    private static boolean answers(Path program) {
        try {
            Process process =
                    new ProcessBuilder(program.toString(), "info")
                            .redirectErrorStream(true)
                            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                            .start();
            if (!process.waitFor(SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return false;
            }
            return process.exitValue() == 0;
        } catch (IOException error) {
            return false;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
