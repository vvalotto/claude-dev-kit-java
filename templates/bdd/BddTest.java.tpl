// Plantilla: clase que ejecuta los escenarios con Cucumber. Hay UNA por módulo: si ya existe, no se
// crea otra. Se guarda en src/test/java/{paquete}/{Modulo}BddTest.java. El final «BddTest» es lo que
// hace que `kit test bdd` la encuentre, y el archivo target/bdd-results.xml es el que lee
// `kit bdd-results`: no los cambies.
//
// {paquete} es el paquete donde están los steps o uno que los contiene.

package {paquete};

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/** Ejecuta los escenarios de src/test/resources/features. */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "{paquete}")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "junit:target/bdd-results.xml")
class {Modulo}BddTest {}
