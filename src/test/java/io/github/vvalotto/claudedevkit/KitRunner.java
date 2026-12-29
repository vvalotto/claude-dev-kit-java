package io.github.vvalotto.claudedevkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

/** Ejecuta el programa sobre un proyecto temporal y guarda lo que muestra. */
public final class KitRunner {

    private final Path project;
    private final Clock clock;
    private String out = "";
    private String err = "";

    public KitRunner(Path project, Clock clock) {
        this.project = project;
        this.clock = clock;
    }

    public int run(String... args) {
        StringWriter outText = new StringWriter();
        StringWriter errText = new StringWriter();
        List<String> all = new ArrayList<>(List.of("--project", project.toString()));
        all.addAll(List.of(args));
        int code =
                KitCommand.commandLine(clock)
                        .setOut(new PrintWriter(outText, true))
                        .setErr(new PrintWriter(errText, true))
                        .execute(all.toArray(String[]::new));
        out = outText.toString();
        err = errText.toString();
        return code;
    }

    /** Espera que el comando pase y muestre el texto. */
    public void passes(String expected, String... args) {
        assertEquals(0, run(args), () -> out + err);
        assertTrue(out.contains(expected), out);
    }

    /** Espera que el comando encuentre un problema y muestre el texto. */
    public void fails(String expected, String... args) {
        assertEquals(1, run(args), () -> out + err);
        assertTrue((out + err).contains(expected), () -> out + err);
    }

    public void write(String path, String content) throws IOException {
        Path file = project.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }

    public String out() {
        return out;
    }

    public String err() {
        return err;
    }
}
