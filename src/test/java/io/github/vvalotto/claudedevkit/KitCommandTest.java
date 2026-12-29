package io.github.vvalotto.claudedevkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class KitCommandTest {

    private final StringWriter out = new StringWriter();
    private final StringWriter err = new StringWriter();
    private final CommandLine kit =
            new CommandLine(new KitCommand())
                    .setOut(new PrintWriter(out, true))
                    .setErr(new PrintWriter(err, true));

    @Test
    void informaSuVersion() {
        assertEquals(0, kit.execute("--version"));
        assertTrue(out.toString().startsWith("kit "), out.toString());
    }

    @Test
    void laAyudaExplicaLosCodigosDeSalida() {
        assertEquals(0, kit.execute("--help"));
        assertTrue(out.toString().contains("Códigos de salida:"), out.toString());
    }

    @Test
    void sinSubcomandoMuestraLaAyudaYFalla() {
        assertEquals(2, kit.execute());
        assertTrue(err.toString().contains("Usage: kit"), err.toString());
    }

    @Test
    void unArgumentoDesconocidoFalla() {
        assertEquals(2, kit.execute("inexistente"));
        assertTrue(err.toString().contains("inexistente"), err.toString());
    }
}
