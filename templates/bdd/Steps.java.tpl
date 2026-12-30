// Plantilla: steps de un .feature (Fase 6). Se guarda en src/test/java/{paquete}/{Tema}Steps.java, en
// el mismo módulo que el .feature.
//
// - Los pasos entran por el punto de entrada público (fachada, API, main), no por clases internas.
// - El código propio es real. Solo se reemplaza el borde externo: red, servicios de terceros, reloj.
// - Los Then verifican lo que el usuario puede observar.
// - Cucumber crea un objeto nuevo por escenario: el estado compartido entre pasos va en atributos.
// - Un mismo texto de paso puede estar en una sola clase de todo el módulo. Los que usan varios
//   .feature van en una clase aparte; para compartir estado con ella hace falta la biblioteca
//   cucumber-picocontainer.
// - Los nombres entre llaves se reemplazan, salvo {int}, {string} y {word}, que son de Cucumber.

package {paquete};

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Pasos de {US_ID}-{slug}.feature. */
public class {Tema}Steps {

    private final {PuntoDeEntrada} sistema = new {PuntoDeEntrada}();
    private {Resultado} resultado;

    @Given("{texto exacto del paso}")
    public void {estadoInicial}() {
        // Prepara el estado a través del sistema.
    }

    @When("{texto del paso con un número} {int}")
    public void {accion}(int valor) {
        resultado = sistema.{operacion}(valor);
    }

    @Then("{texto del paso con un texto entre comillas} {string}")
    public void {resultadoObservable}(String esperado) {
        assertEquals(esperado, resultado.{dato}());
    }
}
