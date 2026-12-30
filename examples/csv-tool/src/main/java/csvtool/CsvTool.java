package csvtool;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** Programa: interpreta los argumentos, delega y muestra el resultado. */
public final class CsvTool {

    private static final String AYUDA =
            """
            Uso: csvtool COMANDO ARGUMENTOS

              convert entrada.csv salida.json       Convierte un CSV en JSON
              filter entrada.csv columna valor      Muestra las filas con ese valor
              merge origen1.csv origen2.csv... salida.csv
                                                     Combina archivos CSV en uno solo
              stats entrada.csv                     Resume filas, columnas y valores vacíos
              sort entrada.csv columna              Ordena las filas de menor a mayor
              select entrada.csv columna1 columna2...
                                                     Muestra solo esas columnas, en ese orden
              --help                                Muestra esta ayuda
            """;

    private final Archivos archivos;
    private final PrintStream salida;
    private final PrintStream errores;

    /**
     * Crea el programa.
     *
     * @param carpeta desde donde se resuelven los nombres de archivo
     * @param salida dónde muestra los resultados
     * @param errores dónde muestra los problemas
     */
    public CsvTool(Path carpeta, PrintStream salida, PrintStream errores) {
        this.archivos = new Archivos(carpeta);
        this.salida = salida;
        this.errores = errores;
    }

    /**
     * Ejecuta el programa y termina con su código.
     *
     * @param argumentos los de la línea de comandos
     */
    public static void main(String[] argumentos) {
        PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream errores = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.exit(new CsvTool(Path.of(""), salida, errores).ejecutar(argumentos));
    }

    /**
     * Ejecuta un comando.
     *
     * @param argumentos comando y sus argumentos
     * @return 0 si salió bien, 1 si no
     */
    public int ejecutar(String... argumentos) {
        try {
            return elegir(argumentos);
        } catch (ErrorCsv error) {
            errores.println("Error: " + error.getMessage());
            return 1;
        }
    }

    private int elegir(String... argumentos) {
        return atenderVariable(argumentos) || atenderFijo(argumentos) ? 0 : 1;
    }

    /** Atiende los comandos que aceptan una cantidad variable de argumentos. */
    private boolean atenderVariable(String... argumentos) {
        if (argumentos.length >= 4 && argumentos[0].equals("merge")) {
            combinar(argumentos);
            return true;
        }
        if (argumentos.length >= 3 && argumentos[0].equals("select")) {
            seleccionar(argumentos);
            return true;
        }
        return false;
    }

    /** Atiende los comandos con una cantidad fija de argumentos. Si no es ninguno, da la ayuda. */
    private boolean atenderFijo(String... argumentos) {
        String pedido = argumentos.length == 0 ? "" : argumentos[0] + " " + argumentos.length;
        switch (pedido) {
            case "convert 3" -> convertir(argumentos[1], argumentos[2]);
            case "filter 4" -> filtrar(argumentos[1], argumentos[2], argumentos[3]);
            case "stats 2" -> estadisticas(argumentos[1]);
            case "sort 3" -> ordenar(argumentos[1], argumentos[2]);
            case "--help 1" -> salida.print(AYUDA);
            default -> {
                errores.print(AYUDA);
                return false;
            }
        }
        return true;
    }

    private void convertir(String entrada, String destino) {
        Tabla tabla = FormatoCsv.leer(archivos.leer(entrada));
        archivos.escribir(destino, FormatoJson.escribir(tabla));
        salida.println(tabla.filas().size() + " filas convertidas en " + destino);
    }

    private void filtrar(String entrada, String columna, String valor) {
        Tabla tabla = FormatoCsv.leer(archivos.leer(entrada));
        salida.print(FormatoCsv.escribir(tabla.filtrar(columna, valor)));
    }

    private void combinar(String... argumentos) {
        List<String> nombres = Arrays.asList(argumentos).subList(1, argumentos.length - 1);
        String destino = argumentos[argumentos.length - 1];
        List<Tabla> tablas = nombres.stream().map(archivos::leer).map(FormatoCsv::leer).toList();
        Tabla combinada = Combinador.combinar(nombres, tablas);
        archivos.escribir(destino, FormatoCsv.escribir(combinada));
        salida.println(combinada.filas().size() + " filas combinadas en " + destino);
    }

    private void estadisticas(String entrada) {
        Tabla tabla = FormatoCsv.leer(archivos.leer(entrada));
        salida.print(FormatoResumen.escribir(Resumen.de(tabla)));
    }

    private void ordenar(String entrada, String columna) {
        Tabla tabla = FormatoCsv.leer(archivos.leer(entrada));
        salida.print(FormatoCsv.escribir(tabla.ordenar(columna)));
    }

    private void seleccionar(String... argumentos) {
        Tabla tabla = FormatoCsv.leer(archivos.leer(argumentos[1]));
        List<String> nombres = Arrays.asList(argumentos).subList(2, argumentos.length);
        salida.print(FormatoCsv.escribir(tabla.elegir(nombres)));
    }
}
