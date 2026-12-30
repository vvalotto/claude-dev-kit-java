package club.reservas.infrastructure.persistence;

import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Guarda las agendas en un archivo de texto, con una línea por reserva. */
public final class AgendasEnArchivo implements Agendas {

    private static final String SEPARADOR = "\t";
    private static final int CAMPOS = 6;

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
                .filter(linea -> linea.reserva().numero().equals(numero))
                .findFirst()
                .map(linea -> de(linea.recurso(), linea.fecha()));
    }

    @Override
    public void guardar(Agenda agenda) {
        Stream<Linea> otras =
                leer().stream().filter(linea -> !linea.esDe(agenda.recurso(), agenda.fecha()));
        Stream<Linea> propias =
                agenda.reservas().stream()
                        .map(reserva -> new Linea(agenda.recurso(), agenda.fecha(), reserva));
        escribir(Stream.concat(otras, propias).map(Linea::texto).toList());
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

    /** Escribe en un archivo aparte y lo renombra: un corte a la mitad no daña el anterior. */
    private void escribir(List<String> lineas) {
        Path nuevo = archivo.resolveSibling(archivo.getFileName() + ".nuevo");
        try {
            Files.createDirectories(archivo.getParent());
            Files.write(nuevo, lineas);
            Files.move(nuevo, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException error) {
            throw new UncheckedIOException("No se pudo escribir " + archivo, error);
        }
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
