package club.bootstrap;

import club.reservas.api.ReservasApi;
import club.reservas.api.ReservasApi.Respuesta;
import club.reservas.application.command.CrearReservaHandler;
import club.reservas.application.query.VerReservaHandler;
import club.reservas.infrastructure.persistence.AgendasEnArchivo;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.UUID;

/** Punto de entrada: crea los adaptadores, los conecta y atiende un comando. */
public final class Club {

    private static final String AYUDA =
            """
            Uso:
              reservar recurso fecha desde hasta nombre
              ver número

            Ejemplo: reservar cancha-1 2027-03-15 10:00 11:00 Ana""";

    private final ReservasApi reservas;

    /**
     * Conecta los objetos de la aplicación.
     *
     * @param datos el archivo donde se guardan las reservas
     * @param reloj la hora del club
     */
    public Club(Path datos, Clock reloj) {
        AgendasEnArchivo agendas = new AgendasEnArchivo(datos);
        this.reservas =
                new ReservasApi(
                        new CrearReservaHandler(
                                agendas, () -> UUID.randomUUID().toString(), reloj),
                        new VerReservaHandler(agendas));
    }

    /**
     * Atiende un comando y termina con código 0 si salió bien o 1 si hubo un error.
     *
     * @param args el comando y sus datos
     */
    public static void main(String[] args) {
        Club club = new Club(Path.of("reservas.txt"), Clock.systemDefaultZone());
        System.exit(club.atender(System.out, System.err, args));
    }

    /**
     * Atiende un comando.
     *
     * @param salida dónde se muestra la respuesta
     * @param errores dónde se muestran los errores
     * @param args el comando y sus datos
     * @return 0 si salió bien, 1 si hubo un error
     */
    public int atender(PrintStream salida, PrintStream errores, String... args) {
        Respuesta respuesta;
        try {
            respuesta = responder(args);
        } catch (UncheckedIOException error) {
            respuesta = new Respuesta(false, error.getMessage());
        }
        (respuesta.aceptada() ? salida : errores).println(respuesta.texto());
        return respuesta.aceptada() ? 0 : 1;
    }

    private Respuesta responder(String... args) {
        if (args.length == 6 && "reservar".equals(args[0])) {
            return reservas.reservar(args[1], args[2], args[3], args[4], args[5]);
        }
        if (args.length == 2 && "ver".equals(args[0])) {
            return reservas.ver(args[1]);
        }
        return new Respuesta(false, AYUDA);
    }
}
