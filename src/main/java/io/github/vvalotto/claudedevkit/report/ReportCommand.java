package io.github.vvalotto.claudedevkit.report;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.StoryId;
import io.github.vvalotto.claudedevkit.check.StoryFacts;
import io.github.vvalotto.claudedevkit.quality.QualityFacts;
import io.github.vvalotto.claudedevkit.tracking.TimeFacts;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Escribe el reporte final con los datos de la historia. Las conclusiones las escribe Claude. */
@Command(
        name = "report",
        description = "Genera el reporte final de una historia, o lo verifica (Fase 9).",
        mixinStandardHelpOptions = true)
public final class ReportCommand implements Callable<Integer> {

    private static final String TEMPLATE = "templates/reporting/implementation-report.md";
    private static final Pattern VARIABLE = Pattern.compile("\\{([A-Z][A-Z_]+)}");
    private static final Pattern PENDING = Pattern.compile("<!--\\s*AGENTE\\b");

    /** Comentarios de la plantilla que no son para Claude. */
    private static final Pattern NOTE =
            Pattern.compile("<!--(?!\\s*AGENTE\\b).*?-->\\s*", Pattern.DOTALL);

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "US", description = "ID de la historia.")
    private String story;

    @Option(
            names = "--check",
            description = "Verifica que el reporte existente no tenga secciones sin completar.")
    private boolean check;

    /** Constructor que usa picocli. */
    public ReportCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() throws IOException {
        String name = "docs/reports/" + StoryId.require(story) + "-report.md";
        Path file = kit.project().resolve(name);
        return check ? check(name, file) : generate(name, file);
    }

    private int generate(String name, Path file) throws IOException {
        if (Files.exists(file)) {
            throw new KitException("Ya existe " + name + ". Para regenerarlo, borralo antes.");
        }
        StoryFacts facts = StoryFacts.read(kit.project(), story);
        Map<String, String> values = new HashMap<>(facts.values());
        values.putAll(QualityFacts.read(kit.project(), story, facts.passedScenarios()));
        values.putAll(TimeFacts.read(kit.project(), story, kit.clock()));
        values.put("US_ID", story);
        values.put(
                "REPORT_DATE",
                LocalDate.ofInstant(kit.clock().instant(), ZoneId.systemDefault()).toString());
        String text = fill(NOTE.matcher(template()).replaceAll(""), values);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
        out().println(
                "✅ " + name + " — faltan completar " + count(PENDING, text) + " sección(es)");
        return 0;
    }

    private int check(String name, Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new KitException("No existe " + name + ".");
        }
        String text = Files.readString(file);
        long pending = count(PENDING, text);
        List<String> unknown =
                VARIABLE.matcher(text).results().map(MatchResult::group).distinct().toList();
        if (pending > 0) {
            out().println("❌ " + pending + " sección(es) sin completar en " + name);
        }
        if (!unknown.isEmpty()) {
            out().println("❌ variables sin reemplazar: " + String.join(", ", unknown));
        }
        if (pending > 0 || !unknown.isEmpty()) {
            return 1;
        }
        out().println("✅ " + name + " — completo");
        return 0;
    }

    /** Reemplaza de una sola vez: un dato que contiene llaves no se vuelve a interpretar. */
    private static String fill(String template, Map<String, String> values) {
        return VARIABLE.matcher(template)
                .replaceAll(
                        variable ->
                                Matcher.quoteReplacement(
                                        values.getOrDefault(variable.group(1), variable.group())));
    }

    /** La plantilla del proyecto, que se puede adaptar, o la que trae el programa. */
    private String template() throws IOException {
        Path own = kit.project().resolve(".claude").resolve(TEMPLATE);
        if (Files.isRegularFile(own)) {
            return Files.readString(own);
        }
        try (InputStream bundled = ReportCommand.class.getResourceAsStream("/kit/" + TEMPLATE)) {
            return new String(bundled.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static long count(Pattern pattern, String text) {
        return pattern.matcher(text).results().count();
    }

    private PrintWriter out() {
        return spec.commandLine().getOut();
    }
}
