package mostrador.app;

import club.reservas.api.ReservasApi;
import club.reservas.application.command.CrearReservaHandler;
import club.reservas.application.query.VerAgendaHandler;
import club.reservas.application.query.VerReservaHandler;
import club.reservas.domain.agenda.Agendas;
import club.reservas.infrastructure.persistence.AgendasEnArchivo;
import club.reservas.infrastructure.persistence.AgendasPostgres;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Properties;
import mostrador.ui.agenda.Oferta;

/** Lee la configuración y crea la entrada al negocio. */
final class Ajustes {

    private Ajustes() {}

    /** Las canchas y el horario, de {@code club.properties}. */
    static Oferta oferta() {
        try (InputStream archivo = Ajustes.class.getResourceAsStream("club.properties");
                Reader texto = new InputStreamReader(archivo, StandardCharsets.UTF_8)) {
            Properties datos = new Properties();
            datos.load(texto);
            return new Oferta(
                    List.of(datos.getProperty("canchas").split(",")),
                    Integer.parseInt(datos.getProperty("abre")),
                    Integer.parseInt(datos.getProperty("cierra")));
        } catch (IOException error) {
            throw new UncheckedIOException("No se pudo leer club.properties", error);
        }
    }

    /**
     * Conecta los casos de uso.
     *
     * @param base la dirección de una base PostgreSQL, o vacío para usar el archivo
     * @param archivo dónde se guardan las reservas
     * @param reloj la hora del club
     * @return la entrada al negocio
     */
    static ReservasApi reservas(String base, Path archivo, Clock reloj) {
        Agendas agendas =
                base.isBlank() ? new AgendasEnArchivo(archivo) : new AgendasPostgres(base);
        return new ReservasApi(
                new CrearReservaHandler(agendas, reloj),
                new VerReservaHandler(agendas),
                new VerAgendaHandler(agendas));
    }
}
