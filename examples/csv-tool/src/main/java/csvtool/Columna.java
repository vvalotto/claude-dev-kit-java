package csvtool;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Una columna de una tabla.
 *
 * @param nombre nombre de la columna
 * @param valores un valor por fila, en el orden de las filas; puede haber vacíos
 */
record Columna(String nombre, List<String> valores) {

    /** Java acepta además textos que nadie llamaría números: {@code NaN}, {@code 10d}. */
    private static final Pattern NUMERO =
            Pattern.compile("[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?");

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
        return NUMERO.matcher(valor.strip()).matches()
                && Double.isFinite(Double.parseDouble(valor));
    }
}
