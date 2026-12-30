// Plantilla: test unitario. Una clase de test por clase de producción y un grupo @Nested por método.
//
// Se completa a partir de docs/plans/{US_ID}-test-design.md y se guarda en el mismo paquete que la
// clase, dentro de src/test/java, con el nombre {Clase}Test.java. El final «Test» es lo que hace que
// `kit test unit` la encuentre.
//
// - Todo lo externo a la clase (repositorio, servicio, reloj, archivo) se reemplaza por un doble.
//   Lo que necesita algo real es de la Fase 5.
// - Un bloque que no aplica se borra. Los métodos marcados `trivial` no llevan test.
// - Los nombres entre llaves se reemplazan. Estos comentarios se borran.

package {paquete};

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tarea T{n}. Casos: docs/plans/{US_ID}-test-design.md. */
class {Clase}Test {

    /** Doble escrito a mano. Si la interfaz tiene varios métodos, es una clase dentro del test. */
    private final {Colaborador} colaborador = {entrada -> respuesta};

    private final {Clase} objeto = new {Clase}(colaborador);

    @Nested
    @DisplayName("{metodo}")
    class {Metodo} {

        // --- Caja negra: particiones de equivalencia (Fase 3, antes de implementar) ---

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "partición válida a, {entrada}, {esperado}",
            "partición válida b, {entrada}, {esperado}"
        })
        void resuelveLasParticionesValidas(String caso, {Tipo} entrada, {Tipo} esperado) {
            assertEquals(esperado, objeto.{metodo}(entrada));
        }

        @Test
        void rechaza{ParticionInvalida}() {
            assertThrows({Excepcion}.class, () -> objeto.{metodo}({entrada}));
        }

        // --- Caja negra: valores límite (solo si la entrada tiene orden y bordes) ---

        @ParameterizedTest(name = "{0}")
        @CsvSource({
            "límite inferior menos 1, {valor}, false",
            "límite inferior, {valor}, true",
            "límite superior, {valor}, true",
            "límite superior más 1, {valor}, false"
        })
        void respetaLosLimites(String caso, {Tipo} valor, boolean valido) {
            assertEquals(valido, objeto.{metodo}(valor));
        }

        // --- Caja blanca: un test por rama, excepción o ciclo sin ejercer (Fase 4) ---

        @Test
        void {ramaQueEjerce}() {
            // preparar, ejecutar, verificar
        }
    }
}
