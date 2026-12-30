package io.github.vvalotto.claudedevkit.quality;

import io.github.vvalotto.claudedevkit.KitException;
import io.github.vvalotto.claudedevkit.Xml;
import io.github.vvalotto.claudedevkit.maven.JavaSource;
import io.github.vvalotto.claudedevkit.maven.MavenProject;
import io.github.vvalotto.claudedevkit.maven.MavenRun;
import io.github.vvalotto.claudedevkit.maven.Module;
import io.github.vvalotto.claudedevkit.maven.TestCounts;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Pattern;
import org.w3c.dom.Element;

/** Cobertura y complejidad de los archivos de la historia, según JaCoCo. */
final class Coverage {

    private static final Path REPORT = Path.of("target", "site", "jacoco", "jacoco.xml");
    private static final Path DATA = Path.of("target", "kit-jacoco.exec");
    private static final double PERCENT = 100.0;
    private static final double ROUNDING = 100.0;

    private final Path project;
    private final TestCounts counts;
    private final List<Integer> complexities = new ArrayList<>();
    private final List<String> unmeasured = new ArrayList<>();
    private final Map<String, List<String>> gaps = new LinkedHashMap<>();
    private final List<RecordConstructor> constructors = new ArrayList<>();
    private int covered;
    private int total;

    private Coverage(Path project, TestCounts counts) {
        this.project = project;
        this.counts = counts;
    }

    /**
     * Corre todos los tests y mide. Todos los módulos anotan en el mismo archivo, porque el código
     * de un módulo también lo ejecutan los tests de los otros.
     */
    static Coverage measure(MavenProject project, List<JavaSource> sources) {
        return measure(project, sources, List.of("verify"));
    }

    /** Corre solo los tests unitarios y mide. */
    static Coverage measureUnit(MavenProject project, List<JavaSource> sources) {
        return measure(project, sources, MavenRun.unitTests());
    }

    private static Coverage measure(
            MavenProject project, List<JavaSource> sources, List<String> goals) {
        Path data = project.root().toAbsolutePath().normalize().resolve(DATA);
        deleteOld(project, data);
        TestCounts.clear(project);
        List<String> arguments = new ArrayList<>(goals);
        arguments.add("-Djacoco.destFile=" + data);
        arguments.add("-Djacoco.append=true");
        MavenRun.require(project, arguments);
        if (!Files.isRegularFile(data)) {
            throw new KitException(
                    "JaCoCo no midió nada. Revisá en el pom.xml que ejecute prepare-agent, que no"
                            + " fije destFile y que argLine conserve @{argLine}.");
        }
        MavenRun.require(
                project,
                List.of("org.jacoco:jacoco-maven-plugin:report", "-Djacoco.dataFile=" + data));
        Coverage coverage = new Coverage(project.root(), TestCounts.read(project));
        sources.stream().filter(source -> !source.isDescriptor()).forEach(coverage::read);
        return coverage;
    }

    /** Porcentaje de líneas y ramas ejecutadas; vacío si no hay código que ejecutar. */
    OptionalDouble percent() {
        return total == 0
                ? OptionalDouble.empty()
                : OptionalDouble.of(round(PERCENT * covered / total));
    }

    /** Líneas y ramas sin ejecutar de cada archivo. No incluye los que están completos. */
    Map<String, List<String>> gaps() {
        return Collections.unmodifiableMap(gaps);
    }

    /** Tests que corrieron al medir. */
    QualityReport.Tests tests() {
        return new QualityReport.Tests(counts.unit(), counts.integration());
    }

    int maxComplexity() {
        return complexities.stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    double averageComplexity() {
        return round(complexities.stream().mapToInt(Integer::intValue).average().orElse(0));
    }

    void check(Thresholds thresholds, Findings findings) {
        unmeasured.forEach(
                path ->
                        findings.fail(
                                Metric.COBERTURA,
                                path + ": JaCoCo no lo midió, está excluido en el pom.xml"));
        OptionalDouble percent = percent();
        if (percent.isPresent() && percent.getAsDouble() < thresholds.minCoverage()) {
            findings.fail(
                    Metric.COBERTURA,
                    "cobertura %s%% < %s%%"
                            .formatted(percent.getAsDouble(), thresholds.minCoverage()));
        }
        constructors.stream()
                .filter(constructor -> constructor.complexity() > thresholds.maxComplexity())
                .forEach(constructor -> findings.fail(Metric.CC, constructor.toString()));
    }

    private void read(JavaSource source) {
        Path file = project.resolve(source.module()).resolve(REPORT);
        if (!Files.isRegularFile(file)) {
            throw new KitException("JaCoCo no generó " + file + ".");
        }
        String fileName = source.name() + ".java";
        Optional<Element> folder =
                Xml.descendants(parse(file), "package").stream()
                        .filter(item -> item.getAttribute("name").equals(source.folder()))
                        .findFirst();
        Optional<Element> measured =
                folder.stream()
                        .flatMap(item -> Xml.children(item, "sourcefile").stream())
                        .filter(item -> item.getAttribute("name").equals(fileName))
                        .findFirst();
        if (measured.isEmpty()) {
            unmeasured.add(source.path());
            return;
        }
        add(measured.get(), "LINE");
        add(measured.get(), "BRANCH");
        List<String> missing =
                Xml.children(measured.get(), "line").stream()
                        .map(Coverage::gap)
                        .flatMap(Optional::stream)
                        .toList();
        if (!missing.isEmpty()) {
            gaps.put(source.path(), missing);
        }
        Xml.children(folder.orElseThrow(), "class").stream()
                .filter(item -> item.getAttribute("sourcefilename").equals(fileName))
                .forEach(item -> readMethods(item, source));
    }

    /** Lo que falta ejecutar en una línea. JaCoCo cuenta aparte sus instrucciones y sus ramas. */
    private static Optional<String> gap(Element line) {
        String place = "línea " + line.getAttribute("nr") + ": ";
        int missedBranches = number(line, "mb");
        if (number(line, "ci") == 0) {
            return Optional.of(place + "no se ejecuta");
        }
        if (missedBranches == 0) {
            return Optional.empty();
        }
        int branches = missedBranches + number(line, "cb");
        return Optional.of(place + "faltan " + missedBranches + " de " + branches + " ramas");
    }

    private void add(Element element, String type) {
        for (Element counter : counters(element, type)) {
            covered += number(counter, "covered");
            total += sum(counter);
        }
    }

    /** CodeGuard no mide el constructor compacto de un record, así que se toma de acá. */
    private void readMethods(Element type, JavaSource source) {
        String name = type.getAttribute("name").replaceFirst(".*[/$]", "");
        boolean isRecord = declaresRecord(source, name);
        for (Element method : Xml.children(type, "method")) {
            int complexity =
                    counters(method, "COMPLEXITY").stream().mapToInt(Coverage::sum).sum();
            complexities.add(complexity);
            if (isRecord && "<init>".equals(method.getAttribute("name"))) {
                String place = source.path() + ":" + method.getAttribute("line");
                constructors.add(new RecordConstructor(name, place, complexity));
            }
        }
    }

    private boolean declaresRecord(JavaSource source, String name) {
        Pattern declaration = Pattern.compile("\\brecord\\s+" + Pattern.quote(name) + "\\b");
        return declaration.matcher(readText(project.resolve(source.path()))).find();
    }

    private static List<Element> counters(Element element, String type) {
        return Xml.children(element, "counter").stream()
                .filter(counter -> counter.getAttribute("type").equals(type))
                .toList();
    }

    private static int sum(Element counter) {
        return number(counter, "covered") + number(counter, "missed");
    }

    private static int number(Element counter, String attribute) {
        return Integer.parseInt(counter.getAttribute(attribute));
    }

    /** JaCoCo declara un DOCTYPE externo, que la lectura segura de XML no acepta. */
    private static Element parse(Path file) {
        String text = readText(file).replaceFirst("<!DOCTYPE[^>]*>", "");
        return Xml.parse(text, file.toString());
    }

    private static String readText(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException error) {
            throw new KitException("No se pudo leer " + file + ": " + error, error);
        }
    }

    private static void deleteOld(MavenProject project, Path data) {
        try {
            Files.deleteIfExists(data);
            for (Module module : project.modules()) {
                Files.deleteIfExists(module.folder().resolve(REPORT));
            }
        } catch (IOException error) {
            throw new KitException("No se pudo borrar la medición anterior: " + error, error);
        }
    }

    private static double round(double value) {
        return Math.round(value * ROUNDING) / ROUNDING;
    }

    /** Constructor de un record. */
    private record RecordConstructor(String type, String place, int complexity) {

        @Override
        public String toString() {
            return "complexity %s — El constructor del record '%s' tiene complejidad %d."
                    .formatted(place, type, complexity);
        }
    }
}
