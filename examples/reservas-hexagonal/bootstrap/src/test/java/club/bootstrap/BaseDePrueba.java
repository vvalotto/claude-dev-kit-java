package club.bootstrap;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** PostgreSQL real para los escenarios. Arranca con el primero que lo pide y necesita Docker. */
final class BaseDePrueba {

    /** Testcontainers lo borra cuando terminan los tests. */
    private static final PostgreSQLContainer BASE = new PostgreSQLContainer("postgres:18-alpine");

    private BaseDePrueba() {}

    /** Devuelve la dirección de una base sin reservas. */
    static String vacia() throws SQLException {
        BASE.start();
        String url =
                BASE.getJdbcUrl()
                        + "&user="
                        + BASE.getUsername()
                        + "&password="
                        + BASE.getPassword();
        try (Connection conexion = DriverManager.getConnection(url);
                Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DROP TABLE IF EXISTS reservas");
        }
        return url;
    }
}
