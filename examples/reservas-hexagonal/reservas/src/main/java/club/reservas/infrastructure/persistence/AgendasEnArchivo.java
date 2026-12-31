package club.reservas.infrastructure.persistence;

import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Codigo;
import club.reservas.domain.agenda.CodigoRepetido;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import club.reservas.domain.agenda.ReservaRechazada;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Guarda las agendas en un archivo de texto, con una línea por reserva. */
public final class AgendasEnArchivo implements Agendas {

    private static final String SEPARADOR = "\t";
    private static final int CAMPOS = 6;
    private static final Set<StandardOpenOption> ABRIR =
            Set.of(StandardOpenOption.CREATE, StandardOpenOption.WRITE);

    private final Path archivo;

    /**
     * Crea el repositorio.
     *
     * @param archivo dónde se guardan; puede no existir todavía
     */
    public AgendasEnArchivo(Path archivo) {
        this.archivo = archivo.toAbsolutePath();
    }

    @Override
    public Agenda de(String recurso, LocalDate fecha) {
        return new Agenda(
                recurso,
                fecha,
                leer().stream()
                        .filter(linea -> linea.esDe(recurso, fecha))
                        .map(Linea::reserva)
                        .toList());
    }

    @Override
    public Optional<Agenda> conReserva(String numero) {
        return leer().stream()
                .filter(linea -> linea.esLaDe(numero))
                .findFirst()
                .map(linea -> de(linea.recurso(), linea.fecha()));
    }

    @Override
    public int ultimoOrden(String prefijo) {
        return leer().stream()
                .mapToInt(linea -> Codigo.orden(prefijo, linea.reserva().numero()))
                .max()
                .orElse(0);
    }

    /** Guarda de a uno por vez, también si el otro es otro programa: el candado es un archivo. */
    @Override
    public void guardar(Agenda agenda) {
        synchronized (AgendasEnArchivo.class) {
            try {
                Files.createDirectories(archivo.getParent());
                try (FileChannel candado = FileChannel.open(alLado(".candado"), ABRIR)) {
                    // Se libera al cerrar el archivo.
                    candado.lock();
                    agregar(agenda);
                }
            } catch (IOException error) {
                throw new UncheckedIOException("No se pudo escribir " + archivo, error);
            }
        }
    }

    /** Vuelve a leer: otro pudo guardar después de que se cargó la agenda. */
    private void agregar(Agenda agenda) throws IOException {
        List<Linea> lineas = new ArrayList<>(leer());
        List<Reserva> guardadas = de(agenda.recurso(), agenda.fecha()).reservas();
        for (Reserva reserva : agenda.nuevas()) {
            comprobar(agenda, guardadas, reserva);
            if (lineas.stream().anyMatch(otra -> otra.esLaDe(reserva.numero()))) {
                throw new CodigoRepetido(reserva.numero());
            }
            lineas.add(new Linea(agenda.recurso(), agenda.fecha(), reserva));
        }
        escribir(lineas.stream().map(Linea::texto).toList());
    }

    private static void comprobar(Agenda agenda, List<Reserva> guardadas, Reserva nueva) {
        for (Reserva guardada : guardadas) {
            if (guardada.horario().seSuperponeCon(nueva.horario())) {
                throw new ReservaRechazada(
                        "%s ya está reservado el %s de %s"
                                .formatted(agenda.recurso(), agenda.fecha(), guardada.horario()));
            }
        }
    }

    private List<Linea> leer() {
        if (Files.notExists(archivo)) {
            return List.of();
        }
        try {
            return Files.readAllLines(archivo).stream().map(this::interpretar).toList();
        } catch (IOException error) {
            throw new UncheckedIOException("No se pudo leer " + archivo, error);
        }
    }

    /** Reemplaza el archivo de una sola vez: quien lee ve el anterior o el nuevo entero. */
    private void escribir(List<String> lineas) throws IOException {
        Path nuevo = alLado(".nuevo");
        Files.write(nuevo, lineas);
        Files.move(nuevo, archivo, StandardCopyOption.ATOMIC_MOVE);
    }

    private Path alLado(String sufijo) {
        return archivo.resolveSibling(archivo.getFileName() + sufijo);
    }

    private Linea interpretar(String texto) {
        String[] campos = texto.split(SEPARADOR, -1);
        try {
            if (campos.length != CAMPOS) {
                throw new IllegalArgumentException("Se esperaban " + CAMPOS + " campos");
            }
            Horario horario = new Horario(LocalTime.parse(campos[3]), LocalTime.parse(campos[4]));
            return new Linea(
                    decodificar(campos[1]),
                    LocalDate.parse(campos[2]),
                    new Reserva(decodificar(campos[0]), horario, decodificar(campos[5])));
        } catch (RuntimeException error) {
            throw new UncheckedIOException(
                    "Hay una línea dañada en " + archivo, new IOException(texto, error));
        }
    }

    private static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }

    private static String decodificar(String valor) {
        return URLDecoder.decode(valor, StandardCharsets.UTF_8);
    }

    /** Una reserva con los datos de su agenda. */
    private record Linea(String recurso, LocalDate fecha, Reserva reserva) {

        boolean esLaDe(String numero) {
            return reserva.tieneNumero(numero);
        }

        boolean esDe(String otroRecurso, LocalDate otraFecha) {
            return recurso.equals(otroRecurso) && fecha.equals(otraFecha);
        }

        String texto() {
            return String.join(
                    SEPARADOR,
                    codificar(reserva.numero()),
                    codificar(recurso),
                    fecha.toString(),
                    reserva.horario().desde().toString(),
                    reserva.horario().hasta().toString(),
                    codificar(reserva.nombre()));
        }
    }
}
