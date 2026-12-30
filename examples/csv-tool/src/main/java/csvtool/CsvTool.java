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
        if (argumentos.length >= 4 && argumentos[0].equals("merge")) {
            combinar(argumentos);
            return 0;
        }
        String pedido = argumentos.length == 0 ? "" : argumentos[0] + " " + argumentos.length;
        switch (pedido) {
            case "convert 3" -> convertir(argumentos[1], argumentos[2]);
            case "filter 4" -> filtrar(argumentos[1], argumentos[2], argumentos[3]);
            case "stats 2" -> estadisticas(argumentos[1]);
            case "--help 1" -> salida.print(AYUDA);
            default -> {
                errores.print(AYUDA);
                return 1;
            }
        }
        return 0;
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
}
