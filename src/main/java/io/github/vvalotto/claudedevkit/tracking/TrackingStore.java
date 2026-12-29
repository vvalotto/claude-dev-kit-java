package io.github.vvalotto.claudedevkit.tracking;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

/** Archivos de tracking de un proyecto, uno por historia. */
final class TrackingStore {

    private static final Path FOLDER = Path.of(".claude", "tracking");
    private static final String SUFFIX = "-tracking.json";
    private static final Pattern VALID_ID = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]*");
    private static final JsonMapper JSON =
            JsonMapper.builder()
                    .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                    .changeDefaultPropertyInclusion(
                            inclusion -> inclusion.withValueInclusion(JsonInclude.Include.ALWAYS))
                    .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                    .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                    .enable(SerializationFeature.INDENT_OUTPUT)
                    .build();

    private final Path project;
    private final Clock clock;

    TrackingStore(Path project, Clock clock) {
        this.project = project;
        this.clock = clock;
    }

    /** Ruta del archivo de una historia, desde la raíz del proyecto. */
    Path pathOf(String id) {
        if (!VALID_ID.matcher(id).matches()) {
            throw new KitException(
                    "El ID «" + id + "» no es válido: usá letras, números, punto, guion y _.");
        }
        return FOLDER.resolve(id + SUFFIX);
    }

    boolean exists(String id) {
        return Files.exists(project.resolve(pathOf(id)));
    }

    Tracking load(String id) {
        Path path = project.resolve(pathOf(id));
        if (!Files.exists(path)) {
            throw new KitException(
                    "No existe tracking para «" + id + "». Iniciar con: kit track init " + id
                            + " <título> <puntos> <producto>");
        }
        return read(path);
    }

    /** La historia en curso. Falla si no hay ninguna o si hay más de una. */
    Tracking active() {
        List<Tracking> open = all().stream().filter(tracking -> !tracking.completed()).toList();
        if (open.isEmpty()) {
            throw new KitException(
                    "No hay tracking activo. Iniciar con: "
                            + "kit track init <US> <título> <puntos> <producto>");
        }
        if (open.size() > 1) {
            String ids =
                    open.stream().map(Tracking::usId).collect(Collectors.joining(", "));
            throw new KitException(
                    "Hay más de un tracking activo: " + ids
                            + ". Cerrá los que sobran con: kit track end <US>");
        }
        return open.getFirst();
    }

    List<Tracking> all() {
        Path folder = project.resolve(FOLDER);
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.getFileName().toString().endsWith(SUFFIX))
                    .sorted()
                    .map(this::read)
                    .toList();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    /** Escribe aparte y reemplaza: una interrupción no deja el archivo a medias. */
    void save(Tracking tracking) {
        TrackingFile file = tracking.snapshot();
        Path target = project.resolve(pathOf(tracking.usId()));
        try {
            Files.createDirectories(target.getParent());
            Path draft = Files.createTempFile(target.getParent(), "kit", ".tmp");
            Files.writeString(draft, JSON.writeValueAsString(file) + "\n");
            Files.move(draft, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException error) {
            throw new KitException("No se pudo guardar " + target + ": " + error, error);
        }
    }

    private Tracking read(Path path) {
        try {
            TrackingFile file = JSON.readValue(Files.readString(path), TrackingFile.class);
            if (file == null || file.metadata() == null || file.timeline() == null
                    || file.timeline().startedAt() == null) {
                throw new KitException("A " + path + " le faltan datos de tracking.");
            }
            return Tracking.restore(file, clock);
        } catch (IOException | JacksonException error) {
            throw new KitException("No se pudo leer " + path + ": " + error.getMessage(), error);
        }
    }
}
