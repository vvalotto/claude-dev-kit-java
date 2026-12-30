// Plantilla: test de integración de un repositorio con una base de datos real.
//
// Usa un PostgreSQL que Maven descarga y el test arranca y apaga: no hay que instalar nada ni tener
// Docker. Para otra base, cambiá solo cómo arranca y su dirección; los casos son los mismos.
//
// En el pom.xml de la raíz, dentro de <dependencyManagement>, la versión de PostgreSQL. Usá la misma
// versión principal que en producción:
//
//   <dependency>
//     <groupId>io.zonky.test.postgres</groupId>
//     <artifactId>embedded-postgres-binaries-bom</artifactId>
//     <version>18.7.0</version>
//     <type>pom</type>
//     <scope>import</scope>
//   </dependency>
//
// En el del módulo que tiene el repositorio (el driver de la base va con <scope>runtime</scope>):
//
//   <dependency>
//     <groupId>io.zonky.test</groupId>
//     <artifactId>embedded-postgres</artifactId>
//     <version>2.2.3</version>
//     <scope>test</scope>
//   </dependency>
//   <!-- El de las Mac con procesador Apple, que la anterior no incluye. -->
//   <dependency>
//     <groupId>io.zonky.test.postgres</groupId>
//     <artifactId>embedded-postgres-binaries-darwin-arm64v8</artifactId>
//     <scope>test</scope>
//   </dependency>
//
// - Se guarda en src/test/java, en el paquete del repositorio, con un nombre que termina en «IT».
// - Los nombres entre llaves se reemplazan. Estos comentarios se borran.

package {paquete};

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** {Repositorio} con una base real. Casos: docs/plans/{US_ID}-test-design.md. */
class {Repositorio}IT {

    /** Uno para toda la clase: arrancarlo lleva unos segundos. */
    private static EmbeddedPostgres base;

    @BeforeAll
    static void arrancar() throws IOException {
        base = EmbeddedPostgres.start();
    }

    @AfterAll
    static void apagar() throws IOException {
        base.close();
    }

    @BeforeEach
    void vaciar() throws SQLException {
        try (Connection conexion = DriverManager.getConnection(url());
                Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DROP TABLE IF EXISTS {tabla}");
        }
    }

    // --- Lo guardado se vuelve a leer igual, desde otra instancia ---

    @Test
    void otraInstanciaLeeLoGuardado() {
        repositorio().guardar({agregado});
        assertEquals({esperado}, repositorio().{consulta}());
    }

    // --- Dos programas cargan el mismo agregado y guardan uno después del otro ---

    @Test
    void {reglaQueSeCuida}AunqueOtroHayaGuardadoAntes() {
        {Agregado} uno = repositorio().{consulta}();
        {Agregado} otro = repositorio().{consulta}();
        uno.{operacion}();
        repositorio().guardar(uno);
        otro.{operacion}();
        assertThrows({Excepcion}.class, () -> repositorio().guardar(otro));
    }

    // --- La base no responde ---

    @Test
    void informaQueLaBaseNoResponde() {
        {Repositorio} sinBase = new {Repositorio}("jdbc:postgresql://localhost:1/x");
        assertThrows({ErrorDeLaBase}.class, () -> sinBase.{consulta}());
    }

    /** Uno nuevo cada vez, como en cada ejecución del programa. */
    private static {Repositorio} repositorio() {
        return new {Repositorio}(url());
    }

    private static String url() {
        return base.getJdbcUrl("postgres", "postgres");
    }
}
