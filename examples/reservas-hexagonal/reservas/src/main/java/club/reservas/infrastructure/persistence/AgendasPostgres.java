package club.reservas.infrastructure.persistence;

import club.reservas.domain.agenda.Agenda;
import club.reservas.domain.agenda.Agendas;
import club.reservas.domain.agenda.Codigo;
import club.reservas.domain.agenda.CodigoRepetido;
import club.reservas.domain.agenda.Horario;
import club.reservas.domain.agenda.Reserva;
import club.reservas.domain.agenda.ReservaRechazada;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Guarda las agendas en PostgreSQL, con una fila por reserva. */
public final class AgendasPostgres implements Agendas {

    /** Código de PostgreSQL para una fila que viola la restricción «sin_superposicion». */
    private static final String SUPERPOSICION = "23P01";

    /** El candado evita que dos programas creen la tabla a la vez. Se libera con el commit. */
    private static final String CREAR =
            """
            SELECT pg_advisory_xact_lock(hashtext('club.reservas'));
            CREATE EXTENSION IF NOT EXISTS btree_gist;
            CREATE TABLE IF NOT EXISTS reservas (
                orden   bigint GENERATED ALWAYS AS IDENTITY,
                numero  text PRIMARY KEY,
                recurso text NOT NULL,
                fecha   date NOT NULL,
                desde   time NOT NULL,
                hasta   time NOT NULL,
                nombre  text NOT NULL,
                CONSTRAINT sin_superposicion EXCLUDE USING gist (
                    recurso WITH =, tsrange(fecha + desde, fecha + hasta) WITH &&)
            )""";

    private static final String LEER =
            """
            SELECT numero, desde, hasta, nombre FROM reservas
            WHERE recurso = ? AND fecha = ? ORDER BY orden""";

    private static final String BUSCAR =
            "SELECT recurso, fecha FROM reservas WHERE lower(numero) = lower(?)";

    private static final String NUMEROS = "SELECT numero FROM reservas WHERE numero LIKE ?";

    /**
     * De a uno por vez: si varios insertan el mismo horario a la vez, cada uno puede quedar
     * esperando a otro y PostgreSQL cancela a los que sobran. Leer no espera.
     */
    private static final String RESERVAR_TURNO =
            "LOCK TABLE reservas IN SHARE ROW EXCLUSIVE MODE";

    private static final String AGREGAR =
            """
            INSERT INTO reservas (numero, recurso, fecha, desde, hasta, nombre)
            VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (numero) DO NOTHING""";

    private final String url;

    /**
     * Crea el repositorio, sin conectarse todavía.
     *
     * @param url la dirección JDBC de la base
     */
    public AgendasPostgres(String url) {
        this.url = url;
    }

    @Override
    public Agenda de(String recurso, LocalDate fecha) {
        return enTransaccion(conexion -> leer(conexion, recurso, fecha));
    }

    @Override
    public Optional<Agenda> conReserva(String numero) {
        return enTransaccion(conexion -> buscar(conexion, numero));
    }

    @Override
    public int ultimoOrden(String prefijo) {
        return enTransaccion(conexion -> ultimoOrden(conexion, prefijo));
    }

    @Override
    public void guardar(Agenda agenda) {
        enTransaccion(conexion -> agregar(conexion, agenda));
    }

    private <T> T enTransaccion(Operacion<T> operacion) {
        try (Connection conexion = DriverManager.getConnection(url)) {
            conexion.setAutoCommit(false);
            preparar(conexion);
            T resultado = operacion.ejecutar(conexion);
            conexion.commit();
            return resultado;
        } catch (SQLException error) {
            throw new BaseNoDisponible(error);
        }
    }

    private static void preparar(Connection conexion) throws SQLException {
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(CREAR);
        }
        conexion.commit();
    }

    private static Agenda leer(Connection conexion, String recurso, LocalDate fecha)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(LEER)) {
            sentencia.setString(1, recurso);
            sentencia.setObject(2, fecha);
            List<Reserva> reservas = new ArrayList<>();
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    reservas.add(reserva(filas));
                }
            }
            return new Agenda(recurso, fecha, reservas);
        }
    }

    private static Reserva reserva(ResultSet fila) throws SQLException {
        Horario horario =
                new Horario(
                        fila.getObject("desde", LocalTime.class),
                        fila.getObject("hasta", LocalTime.class));
        return new Reserva(fila.getString("numero"), horario, fila.getString("nombre"));
    }

    private static Optional<Agenda> buscar(Connection conexion, String numero)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(BUSCAR)) {
            sentencia.setString(1, numero);
            try (ResultSet filas = sentencia.executeQuery()) {
                if (!filas.next()) {
                    return Optional.empty();
                }
                LocalDate fecha = filas.getObject("fecha", LocalDate.class);
                return Optional.of(leer(conexion, filas.getString("recurso"), fecha));
            }
        }
    }

    private static Void agregar(Connection conexion, Agenda agenda) throws SQLException {
        try (Statement turno = conexion.createStatement();
                PreparedStatement sentencia = conexion.prepareStatement(AGREGAR)) {
            turno.execute(RESERVAR_TURNO);
            for (Reserva reserva : agenda.nuevas()) {
                sentencia.setString(1, reserva.numero());
                sentencia.setString(2, agenda.recurso());
                sentencia.setObject(3, agenda.fecha());
                sentencia.setObject(4, reserva.horario().desde());
                sentencia.setObject(5, reserva.horario().hasta());
                sentencia.setString(6, reserva.nombre());
                if (sentencia.executeUpdate() == 0) {
                    throw new CodigoRepetido(reserva.numero());
                }
            }
            return null;
        } catch (SQLException error) {
            if (SUPERPOSICION.equals(error.getSQLState())) {
                throw new ReservaRechazada(
                        agenda.recurso()
                                + " ya está reservado el "
                                + agenda.fecha()
                                + " en un horario que se superpone");
            }
            throw error;
        }
    }

    private static int ultimoOrden(Connection conexion, String prefijo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(NUMEROS)) {
            sentencia.setString(1, prefijo + "-%");
            int ultimo = 0;
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    ultimo = Math.max(ultimo, Codigo.orden(prefijo, filas.getString("numero")));
                }
            }
            return ultimo;
        }
    }

    /** Trabajo con la base dentro de una transacción. */
    @FunctionalInterface
    private interface Operacion<T> {

        T ejecutar(Connection conexion) throws SQLException;
    }
}
