package io.github.vvalotto.claudedevkit.check;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Plan de implementación de una historia. */
final class Plan {

    private static final int MAX_PLACEHOLDERS = 5;
    private static final Pattern COMMENT = Pattern.compile("<!--.*?-->", Pattern.DOTALL);
    private static final Pattern CHECKBOX = Pattern.compile("- \\[[ xX]].*");
    private static final Pattern TASK = Pattern.compile("- \\[([ xX])] T(\\d+) — \\S.*");
    private static final Pattern CONTRACT = Pattern.compile("(\\s+)- Contrato:\\s*(.*)");
    private static final Pattern COVERS = Pattern.compile("\\s+- Cubre:\\s*(.*)");
    private static final Pattern CRITERION = Pattern.compile("AC(\\d+)");
    private static final Pattern ITEM = Pattern.compile("(\\s+)- \\S.*");
    private static final Pattern FILE = Pattern.compile("\\s+- `([^`]+)`.*");
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{[^{}\\n]+}");

    /** Empieza con / al principio de una palabra: {@code src/{x}} no es una. */
    private static final Pattern WEB_ROUTE =
            Pattern.compile("(?<![\\w.}/-])/[^\\s`\"'()]+");

    private static final Pattern ROUTE_PARAMETER =
            Pattern.compile("\\{[a-z][A-Za-z0-9_]*(?::[^{}]+)?}");

    private final List<PlanTask> tasks = new ArrayList<>();
    private final List<String> problems = new ArrayList<>();
    private int contractIndent = -1;

    private Plan() {}

    static Plan parse(String text) {
        Plan plan = new Plan();
        String visible = COMMENT.matcher(text).replaceAll(Plan::onlyLineBreaks);
        plan.findPlaceholders(visible);
        List<String> lines = visible.lines().toList();
        for (int index = 0; index < lines.size(); index++) {
            plan.read(lines.get(index), index + 1);
        }
        return plan;
    }

    List<PlanTask> tasks() {
        return List.copyOf(tasks);
    }

    Set<Integer> criteria() {
        return tasks.stream()
                .flatMap(task -> task.covers().stream())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /**
     * Busca problemas de formato y de cobertura.
     *
     * @param expected cantidad de criterios de la historia, o vacío si no se conoce
     */
    List<String> problems(Optional<Integer> expected) {
        List<String> all = new ArrayList<>(problems);
        if (tasks.isEmpty()) {
            all.add("no hay ninguna tarea con el formato «- [ ] T{n} — nombre»");
        }
        List<Integer> numbers = tasks.stream().map(PlanTask::number).toList();
        if (!numbers.equals(IntStream.rangeClosed(1, tasks.size()).boxed().toList())) {
            all.add(
                    numbers.stream()
                            .map(number -> "T" + number)
                            .collect(
                                    Collectors.joining(", ", "las tareas van seguidas desde T1: ", "")));
        }
        tasks.forEach(task -> task.check(all));
        expected.ifPresent(count -> checkCriteria(count, all));
        return all;
    }

    /** Lo que falta para dar por implementado el plan: tareas sin marcar y archivos ausentes. */
    List<String> pending(Path project) {
        List<String> pending = new ArrayList<>();
        for (PlanTask task : tasks) {
            if (!task.done()) {
                pending.add("T" + task.number() + ": tarea sin completar");
            }
            task.files().stream()
                    .filter(file -> !Files.isRegularFile(project.resolve(file)))
                    .map(file -> "T" + task.number() + ": no existe el archivo " + file)
                    .forEach(pending::add);
        }
        return pending;
    }

    private void checkCriteria(int expected, List<String> all) {
        Set<Integer> missing = Criteria.missing(expected, criteria());
        if (!missing.isEmpty()) {
            all.add("criterios sin tarea: " + Criteria.names(missing));
        }
        Set<Integer> unknown = Criteria.unknown(expected, criteria());
        if (!unknown.isEmpty()) {
            all.add(
                    "tareas que cubren criterios inexistentes (la historia tiene %d): %s"
                            .formatted(expected, Criteria.names(unknown)));
        }
    }

    private void read(String line, int number) {
        Matcher task = TASK.matcher(line);
        if (task.matches()) {
            boolean done = !" ".equals(task.group(1));
            tasks.add(new PlanTask(Integer.parseInt(task.group(2)), number, done));
            contractIndent = -1;
        } else if (!tasks.isEmpty()) {
            if (CHECKBOX.matcher(line).matches()) {
                problems.add(
                        "línea " + number + ": tarea sin el formato «- [ ] T{n} — nombre»");
            } else {
                readDetail(line, tasks.getLast());
            }
        }
    }

    private void readDetail(String line, PlanTask task) {
        Matcher contract = CONTRACT.matcher(line);
        Matcher item = ITEM.matcher(line);
        if (contract.matches()) {
            contractIndent = contract.group(1).length();
            task.startContract(contract.group(2).strip());
        } else if (contractIndent >= 0
                && item.matches()
                && item.group(1).length() > contractIndent) {
            task.addSignature();
        } else {
            contractIndent = -1;
            readFileOrCriteria(line, task);
        }
    }

    private static void readFileOrCriteria(String line, PlanTask task) {
        Matcher covers = COVERS.matcher(line);
        Matcher file = FILE.matcher(line);
        if (covers.matches()) {
            CRITERION
                    .matcher(covers.group(1))
                    .results()
                    .forEach(match -> task.cover(Integer.parseInt(match.group(1))));
        } else if (file.matches()) {
            task.addFile(file.group(1).strip());
        }
    }

    /** Lo que quedó sin completar de la plantilla. Los parámetros de una ruta web no cuentan. */
    private void findPlaceholders(String text) {
        String withoutRoutes =
                WEB_ROUTE
                        .matcher(text)
                        .replaceAll(
                                route ->
                                        Matcher.quoteReplacement(
                                                ROUTE_PARAMETER
                                                        .matcher(route.group())
                                                        .replaceAll("")));
        List<String> found =
                PLACEHOLDER
                        .matcher(withoutRoutes)
                        .results()
                        .map(MatchResult::group)
                        .distinct()
                        .sorted()
                        .toList();
        if (!found.isEmpty()) {
            problems.add(
                    "datos sin completar: "
                            + found.stream()
                                    .limit(MAX_PLACEHOLDERS)
                                    .collect(Collectors.joining(", "))
                            + (found.size() > MAX_PLACEHOLDERS ? "…" : ""));
        }
    }

    /** Conserva los saltos de línea para que los números informados sean los del archivo. */
    private static String onlyLineBreaks(MatchResult comment) {
        return "\n".repeat((int) comment.group().chars().filter(letter -> letter == '\n').count());
    }
}
