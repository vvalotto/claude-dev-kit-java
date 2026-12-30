package csvtool;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Escribe una {@link Tabla} como una lista de objetos JSON. */
public final class FormatoJson {

    private static final char PRIMER_IMPRIMIBLE = ' ';

    private FormatoJson() {}

    /**
     * Escribe una tabla.
     *
     * @param tabla tabla a escribir
     * @return una lista con un objeto por fila; todos los valores son texto
     */
    public static String escribir(Tabla tabla) {
        if (tabla.filas().isEmpty()) {
            return "[]\n";
        }
        return tabla.filas().stream()
                .map(fila -> objeto(tabla.columnas(), fila))
                .collect(Collectors.joining(",\n", "[\n", "\n]\n"));
    }

    private static String objeto(List<String> columnas, List<String> fila) {
        return IntStream.range(0, columnas.size())
                .mapToObj(indice -> texto(columnas.get(indice)) + ": " + texto(fila.get(indice)))
                .collect(Collectors.joining(", ", "  {", "}"));
    }

    private static String texto(String valor) {
        return valor.chars()
                .mapToObj(letra -> escapar((char) letra))
                .collect(Collectors.joining("", "\"", "\""));
    }

    private static String escapar(char letra) {
        return switch (letra) {
            case '"' -> "\\\"";
            case '\\' -> "\\\\";
            case '\n' -> "\\n";
            case '\r' -> "\\r";
            case '\t' -> "\\t";
            default ->
                    letra < PRIMER_IMPRIMIBLE
                            ? "\\u%04x".formatted((int) letra)
                            : String.valueOf(letra);
        };
    }
}
