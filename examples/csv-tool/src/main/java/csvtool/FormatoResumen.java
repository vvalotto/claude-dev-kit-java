package csvtool;

import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Convierte un {@link Resumen} en el texto que ve el usuario. */
public final class FormatoResumen {

    private FormatoResumen() {}

    /**
     * Escribe un resumen.
     *
     * @param resumen resumen a escribir
     * @return el texto con la cantidad de filas, columnas y valores vacíos, y una línea por cada
     *     columna numérica con su promedio, mínimo y máximo redondeados a dos decimales
     */
    public static String escribir(Resumen resumen) {
        Stream<String> cabecera =
                Stream.of(
                        "filas: " + resumen.filas(),
                        "columnas: " + resumen.columnas(),
                        "vacíos: " + resumen.vacios());
        Stream<String> numericas = resumen.numericas().stream().map(FormatoResumen::linea);
        return Stream.concat(cabecera, numericas).collect(Collectors.joining("\n", "", "\n"));
    }

    private static String linea(Resumen.ColumnaNumerica columna) {
        return String.format(
                Locale.ROOT,
                "%s: promedio %.2f, mínimo %.2f, máximo %.2f",
                columna.nombre(),
                columna.promedio(),
                columna.minimo(),
                columna.maximo());
    }
}
