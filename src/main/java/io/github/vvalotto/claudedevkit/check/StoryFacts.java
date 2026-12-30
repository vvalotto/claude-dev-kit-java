package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Datos de una historia para el reporte final, según su contexto, su plan y sus escenarios. */
public final class StoryFacts {

    private static final Pattern CRITERION = Pattern.compile("\\bAC(\\d+)\\b");

    private final ProjectFiles files;
    private final String story;
    private final Map<String, String> values = new HashMap<>();
    private int passed;

    private StoryFacts(Path project, String story) {
        this.files = new ProjectFiles(project);
        this.story = story;
    }

    /**
     * Lee los datos.
     *
     * @param project raíz del proyecto
     * @param story historia
     * @return los datos de la historia
     */
    public static StoryFacts read(Path project, String story) {
        StoryFacts facts = new StoryFacts(project, story);
        Map<String, Object> context =
                FrontMatter.parse(facts.files.readPlanning(story, "context"));
        facts.put("US_TITLE", context.get("us_title"));
        facts.put("PROFILE", context.get("profile"));
        facts.put("PRIORITY", context.get("us_priority"));
        facts.put("POINTS", context.get("us_points"));
        facts.put("COMPONENTS", facts.components());
        boolean bdd = Boolean.TRUE.equals(context.get("bdd"));
        facts.put(
                "CRITERIA",
                bdd
                        ? facts.criteria()
                        : "La historia no incluye escenarios BDD (`bdd: false` en el contexto).");
        return facts;
    }

    /**
     * Informa los textos que reemplazan a las variables de la plantilla.
     *
     * @return texto de cada variable
     */
    public Map<String, String> values() {
        return Map.copyOf(values);
    }

    /**
     * Informa cuántos escenarios pasaron.
     *
     * @return cantidad de escenarios
     */
    public int passedScenarios() {
        return passed;
    }

    private void put(String variable, Object value) {
        values.put(variable, value == null ? "" : value.toString());
    }

    private String components() {
        return Plan.parse(files.readPlanning(story, "plan")).tasks().stream()
                .map(StoryFacts::component)
                .collect(Collectors.joining("\n"));
    }

    private static String component(PlanTask task) {
        String paths =
                task.files().stream()
                        .map(file -> "`" + file + "`")
                        .collect(Collectors.joining(", "));
        return "- %s **T%d — %s**: %s (cubre %s)"
                .formatted(
                        task.done() ? "✅" : "⬜",
                        task.number(),
                        task.name(),
                        paths.isEmpty() ? "—" : paths,
                        task.covers().isEmpty()
                                ? "—"
                                : Criteria.names(new TreeSet<>(task.covers())));
    }

    /** Una fila por escenario; los criterios que se verifican a mano van aparte. */
    private String criteria() {
        Path file = files.feature(story);
        Path xml = ProjectFiles.bddResults(file);
        if (!Files.isRegularFile(xml)) {
            throw new KitException("No existe " + xml + ": falta la Fase 6.");
        }
        Feature feature = Feature.parse(ProjectFiles.read(file));
        BddResults results = BddResults.parse(ProjectFiles.read(xml), xml.toString());
        List<Row> rows = new ArrayList<>();
        for (Scenario scenario : feature.scenarios()) {
            String result = result(results.of(feature.title().orElse(""), scenario));
            String name = scenario.name().replaceFirst("^AC\\d+\\s+[—–-]\\s+", "");
            rows.add(new Row(scenario.criterion().orElse(0), name, result));
        }
        Set<Integer> manual = manual();
        manual.removeAll(feature.criteria());
        manual.forEach(
                number ->
                        rows.add(
                                new Row(
                                        number,
                                        "—",
                                        "verificación manual, confirmada en la Fase 6")));
        Collections.sort(rows);
        return "| Criterio | Escenario | Resultado |\n| --- | --- | --- |\n"
                + rows.stream().map(Row::toString).collect(Collectors.joining("\n"));
    }

    /** El peor resultado de sus ejecuciones: un Scenario Outline tiene una por ejemplo. */
    private String result(List<BddResults.Run> runs) {
        Set<BddResults.Outcome> outcomes =
                runs.stream().map(BddResults.Run::outcome).collect(Collectors.toSet());
        if (outcomes.isEmpty()) {
            return "sin resultado";
        }
        if (outcomes.contains(BddResults.Outcome.FAILED)) {
            return "❌ falla";
        }
        if (outcomes.contains(BddResults.Outcome.EMPTY)) {
            return "❌ no ejecutó ningún paso";
        }
        if (outcomes.contains(BddResults.Outcome.SKIPPED)) {
            return "⚠️ saltado";
        }
        passed++;
        return "✅ pasa";
    }

    private Set<Integer> manual() {
        Path design = files.resolve(ProjectFiles.planning(story, "test-design"));
        if (!Files.isRegularFile(design)) {
            return new TreeSet<>();
        }
        String section = ProjectFiles.section(ProjectFiles.read(design), "Verificación manual");
        return CRITERION
                .matcher(section)
                .results()
                .map(match -> Integer.valueOf(match.group(1)))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /** Fila de la tabla de criterios. */
    private record Row(int criterion, String name, String result) implements Comparable<Row> {

        @Override
        public int compareTo(Row other) {
            return Integer.compare(criterion, other.criterion);
        }

        @Override
        public String toString() {
            return "| AC%d | %s | %s |".formatted(criterion, name.replace("|", "\\|"), result);
        }
    }
}
