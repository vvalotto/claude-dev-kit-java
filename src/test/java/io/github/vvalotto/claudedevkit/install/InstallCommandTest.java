package io.github.vvalotto.claudedevkit.install;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class InstallCommandTest {

    private static final String PROFILES = "skills/implement-us/customizations/";
    private static final String SKILL = ".claude/skills/implement-us/SKILL.md";
    private static final String HEXAGONAL =
            """
            {"profile_metadata": {"display_name": "Hexagonal", "description": "DDD"},
             "variables": {"architecture_pattern": {"default": "hexagonal"}},
             "module_layouts": {"suggested": "por-bc", "options": {
               "por-capa": {"display_name": "Por capa", "description": "Uno por capa"},
               "por-bc": {"display_name": "Por contexto", "description": "Uno por contexto"}}}}
            """;
    private static final String GENERIC =
            """
            {"profile_metadata": {"display_name": "Java", "description": "Sin framework"}}
            """;

    @TempDir private Path temp;
    private final InputStream terminal = System.in;
    private Path project;
    private KitRunner kit;
    private KitRunner source;

    @BeforeEach
    void prepare() throws IOException {
        project = Files.createDirectory(temp.resolve("proyecto"));
        kit = new KitRunner(project, Clock.systemUTC());
        source = new KitRunner(temp.resolve("origen"), Clock.systemUTC());
        source.write("skills/implement-us/SKILL.md", "versión 1");
        source.write("skills/viejo/SKILL.md", "viejo");
        source.write("templates/bdd/scenario.feature", "Feature:");
        source.write(PROFILES + "generic-java.json", GENERIC);
        source.write(PROFILES + "hexagonal.json", HEXAGONAL);
        source.write("codeguard.jar", "jar");
        answer("");
    }

    @AfterEach
    void restoreTerminal() {
        System.setIn(terminal);
    }

    @Test
    void instalaConLoQueEligeElUsuario() throws IOException {
        answer("9\n2\n\n");
        assertEquals(0, install(), kit.out() + kit.err());
        assertTrue(kit.out().contains("  1. Por contexto — Uno por contexto"), kit.out());
        JsonNode config = config();
        assertEquals("hexagonal", config.path("profile").asString());
        assertEquals("por-bc", config.path("module_layout").asString());
        assertEquals("versión 1", read(SKILL));
        assertEquals("jar", read(".claude/lib/codeguard.jar"));
        assertTrue(read(".claude/kit").contains("LC_ALL=C.UTF-8"));
        assertTrue(Files.isExecutable(project.resolve(".claude/kit")));
        assertTrue(read("CLAUDE.md").contains("**División en módulos:** Por contexto"));
    }

    @Test
    void ofrecePrimeroElPerfilMasSimple() throws IOException {
        source.write(PROFILES + "clean.json", HEXAGONAL);
        answer("\n");
        assertEquals(0, install(), kit.out() + kit.err());
        assertEquals("generic-java", config().path("profile").asString());
    }

    @Test
    void sinElProgramaExplicaComoInstalarlo() throws Exception {
        install("--profile", "generic-java");
        Files.deleteIfExists(project.resolve(".claude/lib/kit.jar"));
        Process process =
                new ProcessBuilder(project.resolve(".claude/kit").toString(), "tools")
                        .redirectErrorStream(true)
                        .start();
        String message =
                new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(1, process.waitFor());
        assertTrue(message.contains("java -jar ruta/a/kit.jar install"), message);
    }

    @Test
    void sinRespuestaPideLasOpciones() {
        assertEquals(1, install());
        assertTrue(kit.err().contains("Indicá --profile: generic-java, hexagonal"), kit.err());
        assertEquals(1, install("--profile", "hexagonal"));
        assertTrue(kit.err().contains("Indicá --modules: por-bc, por-capa"), kit.err());
        assertEquals(1, install("--profile", "otro"));
        assertEquals(1, install("--profile", "generic-java", "--modules", "por-bc"));
        assertFalse(Files.exists(project.resolve(".claude")));
    }

    @Test
    void actualizaSinVolverAPreguntar() throws IOException {
        install("--profile", "hexagonal", "--modules", "por-capa");
        kit.write("CLAUDE.md", "mío");
        kit.write(".claude/tracking/US-1-tracking.json", "{}");
        kit.write(".claude/skills/propio/SKILL.md", "propio");
        kit.write(".claude/config.json", read(".claude/config.json").replaceFirst("\\{", "{\"hu\": 1,"));
        source.write("skills/implement-us/SKILL.md", "versión 2");
        Files.delete(temp.resolve("origen/skills/viejo/SKILL.md"));

        assertEquals(0, install(), kit.err());
        assertEquals("versión 2", read(SKILL));
        assertFalse(Files.exists(project.resolve(".claude/skills/viejo/SKILL.md")));
        assertEquals("propio", read(".claude/skills/propio/SKILL.md"));
        assertEquals("mío", read("CLAUDE.md"));
        assertEquals("{}", read(".claude/tracking/US-1-tracking.json"));
        assertEquals("por-capa", config().path("module_layout").asString());
        assertEquals(1, config().path("hu").asInt());
    }

    @Test
    void noPisaLoQueAlguienModifico() throws IOException {
        install("--profile", "generic-java");
        kit.write(SKILL, "cambiado");
        source.write("templates/bdd/scenario.feature", "nueva");
        assertEquals(1, install());
        assertTrue(kit.out().contains("❌ " + SKILL), kit.out());
        assertEquals("Feature:", read(".claude/templates/bdd/scenario.feature"));
        assertEquals(0, install("--force"), kit.err());
        assertEquals("versión 1", read(SKILL));
    }

    @Test
    void quienClonaNoGeneraDiferencias() throws IOException {
        install("--profile", "generic-java");
        String config = read(".claude/config.json");
        Files.delete(project.resolve(".claude/lib/kit-files.txt"));
        assertEquals(0, install(), kit.err());
        assertEquals(config, read(".claude/config.json"));
    }

    @Test
    void avisaSiElProyectoUsaOtraVersion() throws IOException {
        install("--profile", "generic-java");
        Files.delete(project.resolve(".claude/lib/kit-files.txt"));
        kit.write(
                ".claude/config.json",
                "{\"version\": \"0.0.1\", \"profile\": \"generic-java\"}");
        source.write("skills/implement-us/SKILL.md", "versión 2");
        assertEquals(1, install());
        assertTrue(kit.err().contains("el proyecto usa el kit 0.0.1"), kit.err());
        assertEquals("versión 1", read(SKILL));
    }

    @Test
    void loPersonalQuedaFueraDeGit() throws IOException {
        kit.write(".claude/.gitignore", "mio.txt\nlib/\n");
        kit.write(".claude/kit-local.md", "mis ajustes");
        install("--profile", "generic-java");
        assertEquals(0, install(), kit.err());
        assertEquals(
                List.of("mio.txt", "lib/", "kit-local.md"),
                Files.readAllLines(project.resolve(".claude/.gitignore")));
        assertEquals("mis ajustes", read(".claude/kit-local.md"));
    }

    @Test
    void toolsMuestraLoQueCambioEnEstaCopia() throws IOException {
        install("--profile", "generic-java");
        kit.write("pom.xml", "<project/>");
        kit.run("tools");
        assertFalse(kit.out().contains("en esta copia"), kit.out());
        assertFalse(kit.out().contains("ajustes personales"), kit.out());
        kit.write(SKILL, "cambiado");
        kit.write(".claude/kit-local.md", "mis ajustes");
        Files.delete(project.resolve(".claude/templates/bdd/scenario.feature"));
        kit.run("tools");
        assertTrue(kit.out().contains("Hay ajustes personales"), kit.out());
        assertTrue(kit.out().contains("     " + SKILL), kit.out());
        assertTrue(kit.out().contains("     .claude/templates/bdd/scenario.feature"), kit.out());
        assertFalse(kit.out().contains("     .claude/lib"), kit.out());
    }

    @Test
    void conservaUnPerfilPropio() throws IOException {
        install("--profile", "generic-java");
        kit.write(".claude/" + PROFILES + "mio.json", GENERIC);
        assertEquals(0, install("--profile", "mio"), kit.err());
        assertEquals(0, install(), kit.err());
        assertEquals("mio", config().path("profile").asString());
        assertFalse(config().has("module_layout"));
    }

    @Test
    void laPruebaNoCambiaNada() throws IOException {
        assertEquals(0, install("--profile", "generic-java", "--dry-run"));
        assertTrue(kit.out().contains(SKILL), kit.out());
        assertFalse(Files.exists(project.resolve(".claude")));
    }

    @Test
    void informaUnaConfiguracionInvalida() throws IOException {
        kit.write(".claude/config.json", "[]");
        assertEquals(1, install("--profile", "generic-java"));
        kit.write(".claude/config.json", "{");
        assertEquals(1, install("--profile", "generic-java"));
        assertTrue(kit.err().contains("no es un JSON válido"), kit.err());
    }

    @Test
    void traeSusPropiosArchivos() throws IOException {
        assertTrue(Bundle.read().containsKey("skills/implement-us/SKILL.md"));
        assertTrue(Bundle.read().containsKey("templates/reporting/implementation-report.md"));
        assertTrue(Bundle.read().containsKey("templates/maven/mvnw"));
    }

    private int install(String... options) {
        List<String> all = new ArrayList<>(List.of("install"));
        all.addAll(List.of("--source", temp.resolve("origen").toString()));
        all.addAll(List.of("--codeguard", temp.resolve("origen/codeguard.jar").toString()));
        all.addAll(List.of(options));
        return kit.run(all.toArray(String[]::new));
    }

    private static void answer(String text) {
        System.setIn(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    private String read(String path) throws IOException {
        return Files.readString(project.resolve(path));
    }

    private JsonNode config() throws IOException {
        return JsonMapper.shared().readTree(read(".claude/config.json"));
    }
}
