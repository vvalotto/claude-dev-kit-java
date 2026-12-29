package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitCommand;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Verifica el contexto de una historia: el archivo que leen todas las fases. */
@Command(
        name = "context",
        description = "Verifica el contexto de una historia (Fase 0).",
        mixinStandardHelpOptions = true)
public final class ContextCommand implements Callable<Integer> {

    private static final String BDD = "bdd";
    private static final String PHASES = "phases";
    private static final String MATCH = "architecture_match";
    private static final int LAST_PHASE = 9;
    private static final Set<Integer> BDD_PHASES = Set.of(1, 6);
    private static final Map<String, Class<?>> KEYS = keys();

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "US", description = "ID de la historia.")
    private String story;

    /** Constructor que usa picocli. */
    public ContextCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        ProjectFiles files = new ProjectFiles(kit.project());
        Map<String, Object> context = FrontMatter.parse(files.readPlanning(story, "context"));
        Findings findings = new Findings();
        KEYS.forEach((key, type) -> checkKey(context, key, type, findings));
        if (findings.errors().isEmpty()) {
            checkValues(context, files, findings);
        }
        return findings.print(
                spec.commandLine().getOut(),
                ProjectFiles.planning(story, "context"),
                "contexto válido");
    }

    private static void checkKey(
            Map<String, Object> context, String key, Class<?> type, Findings findings) {
        Object value = context.get(key);
        if (value == null) {
            findings.error("falta la clave «" + key + "»");
        } else if (!type.isInstance(value)) {
            findings.error("«" + key + "» tiene un tipo inválido: " + value);
        }
    }

    private void checkValues(Map<String, Object> context, ProjectFiles files, Findings findings) {
        if (!story.equals(context.get("us_id"))) {
            findings.error("us_id «" + context.get("us_id") + "» no coincide con " + story);
        }
        if (!Set.of("true", "false", "unknown").contains(context.get(MATCH).toString())) {
            findings.error(MATCH + " debe ser true, false o unknown");
        }
        checkPhases((List<?>) context.get(PHASES), (Boolean) context.get(BDD), findings);
        String profile = context.get("profile").toString();
        if (!Files.isRegularFile(files.resolve(Profile.pathOf(profile)))) {
            findings.error("el perfil «" + profile + "» no existe");
        }
        if (!Files.isRegularFile(files.resolve(context.get("us_file").toString()))) {
            findings.error("us_file no existe: " + context.get("us_file"));
        }
    }

    private static void checkPhases(List<?> phases, boolean bdd, Findings findings) {
        boolean valid =
                phases.stream()
                        .allMatch(
                                phase ->
                                        phase instanceof Integer number
                                                && number >= 0
                                                && number <= LAST_PHASE);
        if (!valid) {
            findings.error("phases debe ser una lista de números entre 0 y 9");
            return;
        }
        for (int required : List.of(0, LAST_PHASE)) {
            if (!phases.contains(required)) {
                findings.error("phases debe incluir la fase " + required);
            }
        }
        if (bdd && !phases.containsAll(BDD_PHASES)) {
            findings.error("bdd es true pero phases no incluye las fases 1 y 6");
        }
        if (!bdd && phases.stream().anyMatch(BDD_PHASES::contains)) {
            findings.error("bdd es false pero phases incluye las fases 1 o 6");
        }
    }

    private static Map<String, Class<?>> keys() {
        Map<String, Class<?>> keys = new LinkedHashMap<>();
        for (String key : List.of("us_id", "us_title", "us_priority", "us_file", "hu_source",
                "hu_type", "profile", "architecture_pattern", "architecture_doc")) {
            keys.put(key, String.class);
        }
        keys.put("us_points", Integer.class);
        keys.put(BDD, Boolean.class);
        keys.put("project_context", Boolean.class);
        keys.put(PHASES, List.class);
        keys.put(MATCH, Object.class);
        return keys;
    }
}
