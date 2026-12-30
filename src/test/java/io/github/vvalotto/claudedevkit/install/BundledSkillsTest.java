package io.github.vvalotto.claudedevkit.install;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.KitRunner;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

/** Revisa los skills, los perfiles y las plantillas que instala el kit. */
class BundledSkillsTest {

    private static final String IMPLEMENT = "skills/implement-us/";
    private static final String PROFILES = IMPLEMENT + "customizations/";

    /** Restos del kit base. */
    private static final Pattern PYTHON =
            Pattern.compile(
                    "(?i)\\b(pytest|pylint|pyproject|python|radon|jq|docstring|qtbot)\\b|\\.py\\b"
                            + "|validate-setup|tracker_cli|adapt-project");

    private static final Pattern COMMAND =
            Pattern.compile("(?:\\.claude/|`)kit (track )?([a-z][a-z-]+)([^`\\n]*)");
    private static final Pattern OPTION = Pattern.compile("--[a-z][a-z-]+");
    private static final Pattern RESOURCE =
            Pattern.compile("\\.claude/((?:templates|skills)/[\\w./-]+\\.\\w+)");
    private static final Pattern LINK = Pattern.compile("]\\(\\./([^)]+)\\)");

    private final Map<String, String> texts = new TreeMap<>();

    @BeforeEach
    void read() throws IOException {
        Bundle.read().entrySet().stream()
                .filter(file -> !file.getKey().contains("mvnw"))
                .forEach(
                        file ->
                                texts.put(
                                        file.getKey(),
                                        new String(file.getValue(), StandardCharsets.UTF_8)));
    }

    @Test
    void noQuedanRestosDePython() {
        texts.forEach(
                (path, text) ->
                        assertEquals(
                                List.of(),
                                PYTHON.matcher(text).results().map(MatchResult::group).toList(),
                                path));
    }

    @Test
    void soloUsanComandosYOpcionesQueExisten() {
        CommandLine kit = KitCommand.commandLine(Clock.systemUTC());
        TreeSet<String> used = new TreeSet<>();
        texts.forEach(
                (path, text) ->
                        COMMAND.matcher(text)
                                .results()
                                .forEach(use -> used.add(check(kit, use, path))));
        assertTrue(used.containsAll(List.of("tools", "coverage", "report", "history")), "" + used);
    }

    private static String check(CommandLine kit, MatchResult use, String path) {
        CommandLine parent = use.group(1) == null ? kit : kit.getSubcommands().get("track");
        CommandLine command = parent.getSubcommands().get(use.group(2));
        String place = path + ": " + use.group();
        assertTrue(command != null, place);
        OPTION.matcher(use.group(3))
                .results()
                .map(MatchResult::group)
                .forEach(
                        option ->
                                assertTrue(
                                        command.getCommandSpec().findOption(option) != null,
                                        place));
        return use.group(2);
    }

    @Test
    void losArchivosQueNombranExisten() {
        texts.forEach(
                (path, text) -> {
                    RESOURCE.matcher(text)
                            .results()
                            .map(use -> use.group(1))
                            .forEach(name -> assertTrue(texts.containsKey(name), path + ": " + name));
                    Path folder = Path.of(path).getParent();
                    LINK.matcher(text)
                            .results()
                            .map(use -> folder.resolve(use.group(1)).normalize().toString())
                            .map(name -> name.replace('\\', '/'))
                            .forEach(name -> assertTrue(texts.containsKey(name), path + ": " + name));
                });
    }

    @Test
    void losSkillsSoloSeInvocanAMano() {
        List<String> skills =
                texts.keySet().stream().filter(path -> path.startsWith("skills/"))
                        .map(path -> path.split("/")[1])
                        .distinct()
                        .toList();
        assertEquals(6, skills.size(), "" + skills);
        for (String skill : skills) {
            String text = texts.get("skills/" + skill + "/SKILL.md");
            String header = text.substring(0, text.indexOf("\n---\n", 1));
            assertTrue(header.startsWith("---\nname: " + skill + "\ndescription: "), header);
            assertTrue(header.contains("\ndisable-model-invocation: true"), header);
            assertFalse(text.contains("\r"), skill);
        }
    }

    @Test
    void losPerfilesSonValidos(@TempDir Path project) throws IOException {
        KitRunner kit = new KitRunner(project, Clock.systemUTC());
        for (Map.Entry<String, String> file : texts.entrySet()) {
            kit.write(".claude/" + file.getKey(), file.getValue());
        }
        for (String path : texts.keySet()) {
            if (path.startsWith(PROFILES)) {
                String name = path.substring(PROFILES.length()).replace(".json", "");
                kit.write(
                        ".claude/config.json",
                        "{\"profile\": \"" + name + "\", \"module_layout\": \"por-bc\"}");
                kit.passes("✅ Perfil " + name, "profile", name);
            }
        }
    }
}
