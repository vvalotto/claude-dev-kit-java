package csvtool;

import java.util.List;

/**
 * Contenido de un CSV.
 *
 * @param columnas nombres de las columnas
 * @param filas valores de cada fila, en el orden de las columnas
 */
public record Tabla(List<String> columnas, List<List<String>> filas) {

    /** Copia los datos y comprueba que cada fila tenga un valor por columna. */
    public Tabla {
        columnas = List.copyOf(columnas);
        filas = filas.stream().map(List::copyOf).toList();
        for (int indice = 0; indice < filas.size(); indice++) {
            int valores = filas.get(indice).size();
            if (valores != columnas.size()) {
                throw new ErrorCsv(
                        "La fila %d tiene %d valores y hay %d columnas"
                                .formatted(indice + 1, valores, columnas.size()));
            }
        }
    }

    /**
     * Elige las filas donde una columna tiene un valor exacto.
     *
     * @param columna nombre de la columna
     * @param valor valor buscado; distingue mayúsculas
     * @return otra tabla con las mismas columnas y solo esas filas
     * @throws ErrorCsv si la columna no existe
     */
    public Tabla filtrar(String columna, String valor) {
        int posicion = columnas.indexOf(columna);
        if (posicion < 0) {
            throw new ErrorCsv(
                    "No existe la columna «%s». Columnas disponibles: %s"
                            .formatted(columna, String.join(", ", columnas)));
        }
        return new Tabla(
                columnas,
                filas.stream().filter(fila -> fila.get(posicion).equals(valor)).toList());
    }
}
