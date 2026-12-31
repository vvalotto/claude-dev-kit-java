package mostrador;

import club.reservas.api.ReservasApi;
import club.reservas.application.command.CrearReservaHandler;
import club.reservas.application.query.VerAgendaHandler;
import club.reservas.application.query.VerReservaHandler;
import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Codigo;
import club.reservas.domain.agenda.Reserva;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.Executor;
import mostrador.ui.agenda.Oferta;
import mostrador.ui.events.ClubEvents;
import mostrador.ui.tasks.Tasks;

/**
 * Un club con las reglas reales y las reservas en memoria. Son las 09:30 del 15/03/2027.
 *
 * <p>Lo que va en segundo plano espera a {@link #terminarTareas}: así se puede mirar qué pasa
 * mientras tanto.
 */
public final class ClubDePrueba implements Agendas {

    public static final LocalDate HOY = LocalDate.of(2027, 3, 15);
    public static final Clock RELOJ =
            Clock.fixed(Instant.parse("2027-03-15T09:30:00Z"), ZoneOffset.UTC);
    public static final Oferta OFERTA = new Oferta(List.of("cancha-1", "cancha-2"), 8, 12);

    public final ReservasApi api =
            new ReservasApi(
                    new CrearReservaHandler(this, RELOJ),
                    new VerReservaHandler(this),
                    new VerAgendaHandler(this));
    public final ClubEvents eventos = new ClubEvents();

    private final Map<String, List<Reserva>> reservas = new ConcurrentHashMap<>();
    private final Queue<Runnable> pendientes = new ConcurrentLinkedDeque<>();
    private volatile String falla = "";

    /** Tareas que esperan en segundo plano. */
    public Tasks tasks(Executor pantalla) {
        return new Tasks(pendientes::add, pantalla);
    }

    /** Hace todo lo pendiente, y lo que eso genere. */
    public void terminarTareas() {
        while (!pendientes.isEmpty()) {
            pendientes.remove().run();
        }
    }

    /** Hace solo la última tarea pedida, como si las anteriores tardaran más. */
    public void terminarLaUltima() {
        List<Runnable> todas = List.copyOf(pendientes);
        pendientes.clear();
        pendientes.addAll(todas.subList(0, todas.size() - 1));
        todas.getLast().run();
    }

    /** Desde ahora, leer o guardar falla con ese motivo. Vacío, vuelve a andar. */
    public void fallar(String motivo) {
        falla = motivo;
    }

    /** Otra persona reserva hoy, por otro medio. */
    public void reservar(String cancha, String desde, String hasta, String nombre) {
        ReservasApi.Alta alta = api.reservar(cancha, HOY.toString(), desde, hasta, nombre);
        if (!alta.respuesta().aceptada()) {
            throw new IllegalStateException(alta.respuesta().texto());
        }
    }

    @Override
    public Agenda de(String recurso, LocalDate fecha) {
        if (!falla.isEmpty()) {
            throw new IllegalStateException(falla);
        }
        return new Agenda(recurso, fecha, reservas.getOrDefault(recurso + fecha, List.of()));
    }

    @Override
    public Optional<Agenda> conReserva(String numero) {
        return Optional.empty();
    }

    @Override
    public int ultimoOrden(String prefijo) {
        return reservas.values().stream()
                .flatMap(List::stream)
                .mapToInt(reserva -> Codigo.orden(prefijo, reserva.numero()))
                .max()
                .orElse(0);
    }

    @Override
    public void guardar(Agenda agenda) {
        reservas.put(agenda.recurso() + agenda.fecha(), agenda.reservas());
    }
}
