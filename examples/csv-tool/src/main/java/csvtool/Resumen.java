package csvtool;

import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;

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
            Columna columna = columnaDe(tabla, posicion);
            vacios += (int) columna.valores().stream().filter(String::isEmpty).count();
            if (columna.esNumerica()) {
                numericas.add(estadisticasDe(columna));
            }
        }
        return new Resumen(tabla.filas().size(), tabla.columnas().size(), vacios, numericas);
    }

    private static Columna columnaDe(Tabla tabla, int posicion) {
        return new Columna(
                tabla.columnas().get(posicion),
                tabla.filas().stream().map(fila -> fila.get(posicion)).toList());
    }

    private static ColumnaNumerica estadisticasDe(Columna columna) {
        DoubleSummaryStatistics numeros =
                columna.valores().stream()
                        .filter(valor -> !valor.isEmpty())
                        .mapToDouble(Double::parseDouble)
                        .summaryStatistics();
        return new ColumnaNumerica(
                columna.nombre(), numeros.getAverage(), numeros.getMin(), numeros.getMax());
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
