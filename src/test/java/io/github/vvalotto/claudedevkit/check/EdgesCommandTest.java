package io.github.vvalotto.claudedevkit.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.spi.ToolProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/** Compila con javac un proyecto de dos módulos; Maven se reemplaza por un script. */
@DisabledOnOs(OS.WINDOWS)
class EdgesCommandTest {

    private static final String RESERVA = "dominio/src/main/java/r/Reserva.java";
    private static final String REPOSITORIO = "dominio/src/main/java/r/Repositorio.java";
    private static final String ARCHIVO = "app/src/main/java/a/EnArchivo.java";
    private static final String DESIGN = "docs/plans/US-001-test-design.md";
    private static final String ROW = "| `%s` → `%s` | guarda | falla |\n";

    @TempDir private Path project;
    private KitRunner kit;

    @BeforeEach
    void prepare() throws IOException {
        kit = new KitRunner(project, Clock.systemUTC());
        kit.write(
                "pom.xml",
                "<project><modules><module>dominio</module><module>app</module></modules>"
                        + "</project>");
        kit.write("dominio/pom.xml", "<project/>");
        kit.write("app/pom.xml", "<project/>");
        kit.write("mvnw", "exit 0");
        kit.write(RESERVA, "package r; public record Reserva(String sala) {}");
        kit.write(
                REPOSITORIO, "package r; public interface Repositorio { void guardar(Reserva r); }");
        kit.write(
                ARCHIVO,
                """
                package a;
                public class EnArchivo implements r.Repositorio {
                    public void guardar(r.Reserva reserva) {
                        new Runnable() {
                            public void run() { System.out.println(java.time.Clock.systemUTC()); }
                        }.run();
                    }
                }
                """);
        plan(RESERVA, REPOSITORIO, ARCHIVO, "app/src/test/java/a/EnArchivoTest.java");
        compile("dominio", RESERVA, REPOSITORIO);
        compile("app", ARCHIVO);
    }

    @Test
    void muestraLasDependenciasEntreModulos() {
        kit.passes("`" + ARCHIVO + "` → `" + REPOSITORIO + "`", "edges", "US-001");
        assertTrue(kit.out().contains("`" + ARCHIVO + "` → `" + RESERVA + "`"), kit.out());
        assertTrue(kit.out().contains("`" + REPOSITORIO + "` → `" + RESERVA + "`"), kit.out());
        assertFalse(kit.out().contains("`" + RESERVA + "` →"), kit.out());
    }

    @Test
    void losEfectosDeUnaClaseInternaSonDelArchivo() {
        kit.passes(
                ARCHIVO + ": java.io.PrintStream, java.lang.System, java.time.Clock",
                "edges",
                "US-001");
        assertFalse(kit.out().contains("java.lang.String"), kit.out());
    }

    @Test
    void exigeUnaFilaPorDependencia() throws IOException {
        String two = ROW.formatted(ARCHIVO, REPOSITORIO) + ROW.formatted(ARCHIVO, RESERVA);
        String last = ROW.formatted(REPOSITORIO, RESERVA);
        kit.write(DESIGN, "## Integración\n" + two + "## Otra\n" + last);
        kit.fails("1 problema(s)", "edges", "US-001", "--check");
        kit.write(DESIGN, "## Integración\n" + two + last);
        kit.passes("3 dependencia(s) con su fila", "edges", "US-001", "--check");
        kit.write(DESIGN, "## Unitarios\n" + two + last);
        kit.fails("Falta la sección «## Integración»", "edges", "US-001", "--check");
    }

    @Test
    void informaLosPaquetesDeBibliotecas() throws IOException {
        String source = "app/src/main/java/a/Conexion.java";
        kit.write("lib/org/x/Http.java", "package org.x; public class Http {}");
        kit.write(source, "package a; class Conexion { org.x.Http http = new org.x.Http(); }");
        plan(source);
        compile("app", source, "lib/org/x/Http.java");
        kit.passes(source + ": org.x\n", "edges", "US-001");
        assertTrue(kit.out().contains("proyecto:\n  ninguna"), kit.out());
    }

    @Test
    void informaLoQueFalta() throws IOException {
        plan(RESERVA, "app/src/main/java/a/Nada.java");
        kit.fails("no existen: app/src/main/java/a/Nada.java", "edges", "US-001");
        kit.write("app/src/main/java/a/Nada.java", "package a;");
        kit.fails("Maven no compiló app/src/main/java/a/Nada.java", "edges", "US-001");
        plan("README.md");
        kit.fails("no lista archivos Java", "edges", "US-001");
    }

    @Test
    void necesitaQueElProyectoCompile() throws IOException {
        kit.write("mvnw", "echo '[ERROR] COMPILATION ERROR'; echo '[ERROR] falta ;'; exit 1");
        kit.fails("Maven falló:\n   falta ;", "edges", "US-001");
    }

    private void plan(String... files) throws IOException {
        kit.write(
                "docs/plans/US-001-plan.md",
                "- [x] T1 — Reserva\n  - `" + String.join("`\n  - `", files) + "`\n");
    }

    private void compile(String module, String... files) {
        String[] arguments = new String[files.length + 4];
        arguments[0] = "-d";
        arguments[1] = project.resolve(module + "/target/classes").toString();
        arguments[2] = "-cp";
        arguments[3] = project.resolve("dominio/target/classes").toString();
        for (int index = 0; index < files.length; index++) {
            arguments[index + 4] = project.resolve(files[index]).toString();
        }
        ToolProvider javac = ToolProvider.findFirst("javac").orElseThrow();
        assertEquals(0, javac.run(System.out, System.err, arguments));
    }
}
