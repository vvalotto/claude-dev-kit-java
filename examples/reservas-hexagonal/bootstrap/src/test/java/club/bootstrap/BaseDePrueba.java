package club.bootstrap;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** PostgreSQL real para los escenarios. Arranca con el primero que lo pide. */
final class BaseDePrueba {

    /** Se apaga solo cuando terminan los tests. */
    private static EmbeddedPostgres base;

    private BaseDePrueba() {}

    /** Devuelve la dirección de una base sin reservas. */
    static synchronized String vacia() throws IOException, SQLException {
        if (base == null) {
            base = EmbeddedPostgres.start();
        }
        String url = base.getJdbcUrl("postgres", "postgres");
        try (Connection conexion = DriverManager.getConnection(url);
                Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DROP TABLE IF EXISTS reservas");
        }
        return url;
    }
}
