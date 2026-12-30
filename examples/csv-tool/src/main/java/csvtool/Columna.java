package csvtool;

import java.util.List;

/**
 * Una columna de una tabla.
 *
 * @param nombre nombre de la columna
 * @param valores un valor por fila, en el orden de las filas; puede haber vacíos
 */
record Columna(String nombre, List<String> valores) {

    /** Copia la lista de valores. */
    Columna {
        valores = List.copyOf(valores);
    }

    /**
     * Indica si la columna es numérica.
     *
     * @return verdadero si tiene al menos un valor no vacío y todos sus valores no vacíos son
     *     números
     */
    boolean esNumerica() {
        List<String> noVacios = valores.stream().filter(valor -> !valor.isEmpty()).toList();
        return !noVacios.isEmpty() && noVacios.stream().allMatch(Columna::esNumero);
    }

    private static boolean esNumero(String valor) {
        try {
            Double.parseDouble(valor);
            return true;
        } catch (NumberFormatException noEsNumero) {
            return false;
        }
    }
}
