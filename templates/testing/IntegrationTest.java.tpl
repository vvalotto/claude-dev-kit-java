// Plantilla: test de integración. Una clase por dependencia A → B entre archivos del proyecto.
//
// Se completa a partir de la sección «## Integración» de docs/plans/{US_ID}-test-design.md y se
// guarda en src/test/java, en el paquete de A, con el nombre {Origen}{Destino}IT.java. El final «IT»
// es lo que hace que `kit test integration` la encuentre.
//
// - A y B son reales. Solo se reemplaza el borde externo: red, servicios de terceros, reloj, azar.
// - En un proyecto de varios módulos va en el módulo de A, que ya depende del de B.
// - Un bloque que no aplica se borra, con su `n/a — motivo` en la tabla de diseño.
// - Los nombres entre llaves se reemplazan. Estos comentarios se borran.

package {paquete};

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** {Origen} usa {Destino}. Casos: docs/plans/{US_ID}-test-design.md. */
class {Origen}{Destino}IT {

    /** JUnit crea la carpeta antes de cada test y la borra después. */
    @TempDir private Path carpeta;

    private {Destino} destino;
    private {Origen} origen;

    @BeforeEach
    void conectar() {
        destino = new {Destino}(carpeta);
        origen = new {Origen}(destino);
    }

    // --- Camino feliz: lo que A devuelve gracias a B, y el efecto que queda en B ---

    @Test
    void {operacion}ProduceElEfectoEsperado() {
        assertEquals({esperado}, origen.{operacion}({entrada}));
        assertEquals({efecto}, destino.{consulta}());
    }

    // --- Falla del contrato: excepción que B declara, o respuesta vacía o inválida ---

    @Test
    void {operacion}ManejaLaFallaDe{Destino}() {
        assertThrows({Excepcion}.class, () -> origen.{operacion}({entradaQueHaceFallarAlDestino}));
    }
}
