package io.github.vvalotto.claudedevkit.check;

import io.github.vvalotto.claudedevkit.KitException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Encabezado de un archivo Markdown: líneas {@code clave: valor} entre dos {@code ---}. */
final class FrontMatter {

    private static final String LIMIT = "---";
    private static final Pattern INTEGER = Pattern.compile("-?\\d{1,9}");
    private static final Pattern COMMENT = Pattern.compile("\\s+#.*");

    private FrontMatter() {}

    /** Lee el encabezado. Cada valor es un texto, un entero, un booleano o una lista. */
    static Map<String, Object> parse(String text) {
        List<String> lines = text.lines().map(String::strip).toList();
        if (lines.isEmpty() || !LIMIT.equals(lines.getFirst())) {
            throw new KitException("El archivo no empieza con un encabezado «---».");
        }
        List<String> rest = lines.subList(1, lines.size());
        int end = rest.indexOf(LIMIT);
        if (end < 0) {
            throw new KitException("El encabezado no se cierra con «---».");
        }
        Map<String, Object> values = new HashMap<>();
        for (String line : rest.subList(0, end)) {
            if (!line.isEmpty() && !line.startsWith("#")) {
                readLine(line, values);
            }
        }
        return values;
    }

    private static void readLine(String line, Map<String, Object> values) {
        String[] parts = line.split(":", 2);
        if (parts.length < 2) {
            throw new KitException("Línea inválida en el encabezado: «" + line + "».");
        }
        values.put(parts[0].strip(), value(parts[1].strip()));
    }

    private static Object value(String raw) {
        if (raw.startsWith("\"")) {
            int end = raw.indexOf('"', 1);
            return end < 0 ? raw.substring(1) : raw.substring(1, end);
        }
        String text = COMMENT.matcher(raw).replaceFirst("");
        if (text.startsWith("[") && text.endsWith("]")) {
            return Arrays.stream(text.substring(1, text.length() - 1).split(","))
                    .map(String::strip)
                    .filter(item -> !item.isEmpty())
                    .map(FrontMatter::scalar)
                    .toList();
        }
        return scalar(text);
    }

    private static Object scalar(String text) {
        if ("true".equals(text) || "false".equals(text)) {
            return Boolean.valueOf(text);
        }
        return INTEGER.matcher(text).matches() ? Integer.valueOf(text) : text;
    }
}
