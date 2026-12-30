package io.github.vvalotto.claudedevkit.quality;

import io.github.vvalotto.claudedevkit.KitCommand;
import io.github.vvalotto.claudedevkit.check.PlanFiles;
import io.github.vvalotto.claudedevkit.maven.JavaSource;
import io.github.vvalotto.claudedevkit.maven.MavenProject;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/** Control de calidad de una historia, sobre los archivos de su plan. */
@Command(
        name = "quality",
        description = "Mide la calidad de los archivos del plan (Fase 7).",
        mixinStandardHelpOptions = true)
public final class QualityCommand implements Callable<Integer> {

    @ParentCommand private KitCommand kit;
    @Spec private CommandSpec spec;

    @Parameters(paramLabel = "US", description = "ID de la historia.")
    private String story;

    @Option(
            names = "--accept",
            paramLabel = "METRICA=MOTIVO",
            description =
                    "Excepción que pidió el usuario para una métrica: ${COMPLETION-CANDIDATES}.")
    private Map<Metric, String> accepted = Map.of();

    @Option(
            names = "--check",
            description = "No mide: verifica que el informe existente esté aprobado.")
    private boolean check;

    /** Constructor que usa picocli. */
    public QualityCommand() {
        // Los campos los completa picocli.
    }

    @Override
    public Integer call() {
        if (accepted.values().stream().anyMatch(String::isBlank)) {
            throw new ParameterException(spec.commandLine(), "Falta el motivo de la excepción.");
        }
        if (check) {
            return checkReport();
        }
        List<JavaSource> sources = PlanFiles.production(kit.project(), story);
        Thresholds thresholds = Thresholds.read(kit.project());
        Findings findings = new Findings();
        CodeGuard codeGuard = CodeGuard.run(kit.project(), sources);
        codeGuard.check(sources.size(), findings);
        Coverage coverage = Coverage.measure(MavenProject.read(kit.project()), sources);
        coverage.check(thresholds, findings);

        QualityReport report = report(sources, thresholds, findings, codeGuard, coverage);
        report.write(kit.project());
        print(report);
        return QualityReport.APPROVED.equals(report.state()) ? 0 : 1;
    }

    private int checkReport() {
        String state = QualityReport.read(kit.project(), story).state();
        spec.commandLine().getOut().println(state + " — " + QualityReport.pathOf(story));
        return QualityReport.APPROVED.equals(state) ? 0 : 1;
    }

    private QualityReport report(
            List<JavaSource> sources,
            Thresholds thresholds,
            Findings findings,
            CodeGuard codeGuard,
            Coverage coverage) {
        Map<Metric, List<String>> failures = findings.failures();
        List<String> used =
                failures.keySet().stream()
                        .filter(accepted::containsKey)
                        .map(metric -> metric + ": " + accepted.get(metric))
                        .toList();
        OptionalDouble percent = coverage.percent();
        return new QualityReport(
                story,
                LocalDate.ofInstant(kit.clock().instant(), ZoneId.systemDefault()).toString(),
                "codeguard",
                sources.stream().map(JavaSource::path).toList(),
                new QualityReport.Metrics(
                        codeGuard.totals(),
                        coverage.maxComplexity(),
                        coverage.averageComplexity(),
                        percent.isPresent() ? percent.getAsDouble() : null),
                coverage.tests(),
                new QualityReport.Limits(thresholds.maxComplexity(), thresholds.minCoverage()),
                failures,
                findings.warnings(),
                used,
                accepted.keySet().containsAll(failures.keySet())
                        ? QualityReport.APPROVED
                        : QualityReport.REJECTED,
                String.join("; ", used));
    }

    private void print(QualityReport report) {
        PrintWriter out = spec.commandLine().getOut();
        report.failures().forEach((metric, all) -> all.forEach(item -> out.println("❌ " + item)));
        report.warnings().forEach(warning -> out.println("⚠️  " + warning));
        report.exceptions().forEach(item -> out.println("⚠️  excepción aceptada — " + item));
        QualityReport.Metrics metrics = report.metrics();
        out.println("Complejidad máxima: " + metrics.maxComplexity());
        out.println(
                "Cobertura: "
                        + (metrics.coverage() == null ? "no aplica" : metrics.coverage() + "%"));
        out.println();
        out.println(report.state() + " — " + QualityReport.pathOf(story));
    }
}
