package csvtool;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Convierte entre el texto de un CSV y una {@link Tabla}. */
public final class FormatoCsv {

    private static final char COMILLA = '"';

    private FormatoCsv() {}

    /**
     * Interpreta un texto. La primera línea son las columnas.
     *
     * @param texto contenido de un archivo CSV; las líneas vacías se ignoran
     * @return la tabla
     * @throws ErrorCsv si está vacío, tiene una comilla sin cerrar o una fila incompleta
     */
    public static Tabla leer(String texto) {
        List<List<String>> lineas = new Lector().leer(texto);
        if (lineas.isEmpty()) {
            throw new ErrorCsv("El archivo está vacío");
        }
        return new Tabla(lineas.getFirst(), lineas.subList(1, lineas.size()));
    }

    /**
     * Escribe una tabla.
     *
     * @param tabla tabla a escribir
     * @return el texto, con una línea por fila
     */
    public static String escribir(Tabla tabla) {
        return Stream.concat(Stream.of(tabla.columnas()), tabla.filas().stream())
                .map(FormatoCsv::linea)
                .collect(Collectors.joining());
    }

    private static String linea(List<String> valores) {
        return valores.stream().map(FormatoCsv::entreComillas).collect(Collectors.joining(","))
                + "\n";
    }

    private static String entreComillas(String valor) {
        boolean especial = valor.chars().anyMatch(letra -> ",\"\r\n".indexOf(letra) >= 0);
        return especial ? COMILLA + valor.replace("\"", "\"\"") + COMILLA : valor;
    }

    /** Recorre el texto letra por letra, porque una coma o un salto pueden ser parte de un valor. */
    private static final class Lector {

        private final List<List<String>> lineas = new ArrayList<>();
        private final StringBuilder valor = new StringBuilder();
        private List<String> valores = new ArrayList<>();
        private boolean abierta;
        private boolean conContenido;

        List<List<String>> leer(String texto) {
            for (int posicion = 0; posicion < texto.length(); posicion++) {
                char letra = texto.charAt(posicion);
                conContenido |= letra != '\n' && letra != '\r';
                if (letra == COMILLA) {
                    alternar(posicion > 0 && texto.charAt(posicion - 1) == COMILLA);
                } else if (abierta) {
                    valor.append(letra);
                } else {
                    separar(letra);
                }
            }
            if (abierta) {
                throw new ErrorCsv("Hay una comilla sin cerrar");
            }
            cerrarLinea();
            return lineas;
        }

        /** Dos comillas seguidas dentro de un valor son una comilla. */
        private void alternar(boolean repetida) {
            if (!abierta && repetida) {
                valor.append(COMILLA);
            }
            abierta = !abierta;
        }

        private void separar(char letra) {
            if (letra == ',') {
                cerrarValor();
            } else if (letra == '\n') {
                cerrarLinea();
            } else if (letra != '\r') {
                valor.append(letra);
            }
        }

        private void cerrarValor() {
            valores.add(valor.toString());
            valor.setLength(0);
        }

        private void cerrarLinea() {
            if (conContenido) {
                conContenido = false;
                cerrarValor();
                lineas.add(valores);
                valores = new ArrayList<>();
            }
        }
    }
}
