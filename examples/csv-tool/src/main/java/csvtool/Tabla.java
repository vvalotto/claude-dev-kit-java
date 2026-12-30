package csvtool;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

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
        int posicion = posicionDe(columna);
        return new Tabla(
                columnas,
                filas.stream().filter(fila -> fila.get(posicion).equals(valor)).toList());
    }

    /**
     * Ordena las filas de menor a mayor por una columna. Compara números si la columna es numérica;
     * si no, textos, carácter por carácter.
     *
     * @param columna nombre de la columna
     * @return otra tabla con todas las filas; las de igual valor conservan su orden y las que
     *     tienen el valor vacío van al final
     * @throws ErrorCsv si la columna no existe
     */
    public Tabla ordenar(String columna) {
        int posicion = posicionDe(columna);
        Columna valores =
                new Columna(columna, filas.stream().map(fila -> fila.get(posicion)).toList());
        Comparator<String> deMenorAMayor =
                valores.esNumerica()
                        ? Comparator.comparingDouble(Double::parseDouble)
                        : Comparator.naturalOrder();
        Stream<List<String>> conValor =
                filas.stream()
                        .filter(fila -> !fila.get(posicion).isEmpty())
                        .sorted(Comparator.comparing(fila -> fila.get(posicion), deMenorAMayor));
        Stream<List<String>> sinValor =
                filas.stream().filter(fila -> fila.get(posicion).isEmpty());
        return new Tabla(columnas, Stream.concat(conValor, sinValor).toList());
    }

    /**
     * Elige algunas columnas.
     *
     * @param nombres columnas a conservar, en el orden deseado; al menos una
     * @return otra tabla con todas las filas y solo esas columnas
     * @throws ErrorCsv si alguna columna no existe; nombra la primera
     */
    public Tabla elegir(List<String> nombres) {
        List<Integer> posiciones = nombres.stream().map(this::posicionDe).toList();
        return new Tabla(
                nombres,
                filas.stream().map(fila -> posiciones.stream().map(fila::get).toList()).toList());
    }

    private int posicionDe(String columna) {
        int posicion = columnas.indexOf(columna);
        if (posicion < 0) {
            throw new ErrorCsv(
                    "No existe la columna «%s». Columnas disponibles: %s"
                            .formatted(columna, String.join(", ", columnas)));
        }
        return posicion;
    }
}
