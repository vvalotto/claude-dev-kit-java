package csvtool;

import java.util.ArrayList;
import java.util.List;

/** Combina en una sola tabla las filas de varias tablas nombradas, en el orden dado. */
public final class Combinador {

    private Combinador() {}

    /**
     * Combina varias tablas.
     *
     * @param nombres nombre de cada archivo, en el mismo orden que {@code tablas}
     * @param tablas tabla leída de cada archivo
     * @return una tabla con las columnas de la primera y las filas de todas, en orden
     * @throws ErrorCsv si alguna tabla, a partir de la segunda, tiene columnas distintas a las de
     *     la primera; el mensaje nombra el primer elemento de {@code nombres} en esa situación
     */
    public static Tabla combinar(List<String> nombres, List<Tabla> tablas) {
        List<String> columnas = tablas.getFirst().columnas();
        List<List<String>> filas = new ArrayList<>();
        for (int indice = 0; indice < tablas.size(); indice++) {
            Tabla tabla = tablas.get(indice);
            if (!tabla.columnas().equals(columnas)) {
                throw new ErrorCsv(
                        "Los encabezados de " + nombres.get(indice) + " no coinciden");
            }
            filas.addAll(tabla.filas());
        }
        return new Tabla(columnas, filas);
    }
}
