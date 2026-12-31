package club.reservas.domain.agenda;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;

/**
 * El código que identifica una reserva, como «VICTOR-1».
 *
 * @param prefijo el que corresponde al nombre de quien reserva
 * @param orden desde 1, uno más por cada reserva con ese prefijo
 */
public record Codigo(String prefijo, int orden) {

    private static final String SIN_LETRAS = "RESERVA";
    private static final String SEPARADOR = "-";

    /**
     * Arma el prefijo de un nombre.
     *
     * @param nombre quién reserva
     * @return la primera palabra que tenga letras de la A a la Z, en mayúsculas y sin tildes, o
     *     «RESERVA» si no hay ninguna
     */
    public static String prefijo(String nombre) {
        String sinTildes =
                Normalizer.normalize(nombre, Normalizer.Form.NFD).toUpperCase(Locale.ROOT);
        return Arrays.stream(sinTildes.split("\\s+"))
                .map(palabra -> palabra.replaceAll("[^A-Z]", ""))
                .filter(palabra -> !palabra.isEmpty())
                .findFirst()
                .orElse(SIN_LETRAS);
    }

    /**
     * Lee el orden del número de una reserva.
     *
     * @param prefijo el que se busca
     * @param numero el de la reserva, que puede ser uno largo, de antes de que hubiera códigos
     * @return el orden, o 0 si el número no es un código con ese prefijo
     */
    public static int orden(String prefijo, String numero) {
        String inicio = prefijo + SEPARADOR;
        String resto = numero.startsWith(inicio) ? numero.substring(inicio.length()) : "";
        return resto.matches("[0-9]{1,9}") ? Integer.parseInt(resto) : 0;
    }

    @Override
    public String toString() {
        return prefijo + SEPARADOR + orden;
    }
}
