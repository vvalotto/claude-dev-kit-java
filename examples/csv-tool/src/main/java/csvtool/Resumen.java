package csvtool;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Resumen del contenido de una tabla.
 *
 * @param filas cantidad de filas
 * @param columnas cantidad de columnas
 * @param vacios cantidad de valores vacíos, en toda la tabla
 * @param numericas estadísticas de las columnas numéricas, en el orden de las columnas de la tabla
 */
public record Resumen(int filas, int columnas, int vacios, List<ColumnaNumerica> numericas) {

    /** Copia la lista de columnas numéricas. */
    public Resumen {
        numericas = List.copyOf(numericas);
    }

    /**
     * Calcula el resumen de una tabla.
     *
     * @param tabla tabla a resumir
     * @return su resumen; una columna es numérica si tiene al menos un valor no vacío y todos sus
     *     valores no vacíos son números
     */
    public static Resumen de(Tabla tabla) {
        int vacios = 0;
        List<ColumnaNumerica> numericas = new ArrayList<>();
        for (int posicion = 0; posicion < tabla.columnas().size(); posicion++) {
            List<String> valores = valoresDe(tabla, posicion);
            vacios += (int) valores.stream().filter(String::isEmpty).count();
            numericaDe(tabla.columnas().get(posicion), valores).ifPresent(numericas::add);
        }
        return new Resumen(tabla.filas().size(), tabla.columnas().size(), vacios, numericas);
    }

    private static List<String> valoresDe(Tabla tabla, int posicion) {
        return tabla.filas().stream().map(fila -> fila.get(posicion)).toList();
    }

    private static Optional<ColumnaNumerica> numericaDe(String nombre, List<String> valores) {
        List<String> noVacios = valores.stream().filter(valor -> !valor.isEmpty()).toList();
        if (noVacios.isEmpty()) {
            return Optional.empty();
        }
        List<Double> numeros = new ArrayList<>();
        for (String valor : noVacios) {
            try {
                numeros.add(Double.valueOf(valor));
            } catch (NumberFormatException noEsNumero) {
                return Optional.empty();
            }
        }
        double promedio = numeros.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        double minimo = numeros.stream().mapToDouble(Double::doubleValue).min().orElseThrow();
        double maximo = numeros.stream().mapToDouble(Double::doubleValue).max().orElseThrow();
        return Optional.of(new ColumnaNumerica(nombre, promedio, minimo, maximo));
    }

    /**
     * Estadísticas de una columna numérica.
     *
     * @param nombre nombre de la columna
     * @param promedio promedio de sus valores no vacíos
     * @param minimo valor mínimo de sus valores no vacíos
     * @param maximo valor máximo de sus valores no vacíos
     */
    public record ColumnaNumerica(String nombre, double promedio, double minimo, double maximo) {}
}
