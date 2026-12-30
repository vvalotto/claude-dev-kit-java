// Plantilla: test de integración de un repositorio con una base de datos real.
//
// Testcontainers levanta la base en Docker antes del primer test y la borra al final. Docker tiene
// que estar en funcionamiento. La imagen es del mismo tipo y versión que la base de producción.
//
// En el pom.xml de la raíz, dentro de <dependencyManagement>:
//
//   <dependency>
//     <groupId>org.testcontainers</groupId>
//     <artifactId>testcontainers-bom</artifactId>
//     <version>2.0.5</version>
//     <type>pom</type>
//     <scope>import</scope>
//   </dependency>
//
// En el del módulo que tiene el repositorio, con <scope>test</scope>: testcontainers-junit-jupiter y
// la de la base, por ejemplo testcontainers-postgresql (las dos de org.testcontainers). El driver de
// la base va con <scope>runtime</scope>.
//
// - Se guarda en src/test/java, en el paquete del repositorio, con un nombre que termina en «IT».
// - Los nombres entre llaves se reemplazan. Estos comentarios se borran.

package {paquete};

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** {Repositorio} con una base real. Casos: docs/plans/{US_ID}-test-design.md. */
@Testcontainers
class {Repositorio}IT {

    /** Uno para toda la clase: arrancarlo lleva unos segundos. */
    @Container
    private static final PostgreSQLContainer BASE = new PostgreSQLContainer("{imagen:version}");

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
        return BASE.getJdbcUrl()
                + "&user="
                + BASE.getUsername()
                + "&password="
                + BASE.getPassword();
    }
}
