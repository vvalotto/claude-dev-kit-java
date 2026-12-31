package club.bootstrap;

import club.reservas.api.ReservasApi;
import club.reservas.api.ReservasApi.Respuesta;
import club.reservas.application.command.CrearReservaHandler;
import club.reservas.application.query.VerAgendaHandler;
import club.reservas.application.query.VerReservaHandler;
import club.reservas.domain.agenda.Agendas;
import club.reservas.infrastructure.persistence.AgendasEnArchivo;
import club.reservas.infrastructure.persistence.AgendasPostgres;
import club.reservas.infrastructure.persistence.BaseNoDisponible;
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
              agenda recurso fecha

            Ejemplo: reservar cancha-1 2027-03-15 10:00 11:00 Ana""";

    private static final String BASE = "CLUB_DB";

    private final ReservasApi reservas;

    /**
     * Conecta los objetos de la aplicación.
     *
     * @param agendas dónde se guardan las reservas
     * @param reloj la hora del club
     */
    public Club(Agendas agendas, Clock reloj) {
        this.reservas =
                new ReservasApi(
                        new CrearReservaHandler(
                                agendas, () -> UUID.randomUUID().toString(), reloj),
                        new VerReservaHandler(agendas),
                        new VerAgendaHandler(agendas));
    }

    /**
     * Atiende un comando y termina con código 0 si salió bien o 1 si hubo un error.
     *
     * @param args el comando y sus datos
     */
    public static void main(String[] args) {
        Club club = new Club(agendas(System.getenv(BASE)), Clock.systemDefaultZone());
        System.exit(club.atender(System.out, System.err, args));
    }

    /**
     * Elige dónde se guardan las reservas.
     *
     * @param base la dirección de la base de datos, o nulo o vacío para usar el archivo
     * @return el repositorio
     */
    static Agendas agendas(String base) {
        return base == null || base.isBlank()
                ? new AgendasEnArchivo(Path.of("reservas.txt"))
                : new AgendasPostgres(base);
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
        } catch (UncheckedIOException | BaseNoDisponible error) {
            respuesta = new Respuesta(false, error.getMessage());
        }
        (respuesta.aceptada() ? salida : errores).println(respuesta.texto());
        return respuesta.aceptada() ? 0 : 1;
    }

    private Respuesta responder(String... args) {
        if (args.length == 6 && "reservar".equals(args[0])) {
            return reservas.reservar(args[1], args[2], args[3], args[4], args[5]).respuesta();
        }
        if (args.length == 2 && "ver".equals(args[0])) {
            return reservas.ver(args[1]);
        }
        if (args.length == 3 && "agenda".equals(args[0])) {
            return reservas.agenda(args[1], args[2]).respuesta();
        }
        return new Respuesta(false, AYUDA);
    }
}
