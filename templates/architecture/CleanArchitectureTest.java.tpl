// Plantilla: reglas de capas de un proyecto con Clean Architecture. Hay una sola por proyecto.
//
// Va en el módulo bootstrap, que ve a todos los demás:
// bootstrap/src/test/java/{ruta del paquete}/bootstrap/ArquitecturaTest.java
//
// - {paquete} es el paquete base del proyecto, por ejemplo «ar.edu.uner.turnos».
// - El final «Test» hace que `kit test unit` la ejecute al cerrar cada tarea.
// - Una regla no se borra ni se afloja para que pase una historia: se corrige el código.
// - Estos comentarios se borran.

package {paquete}.bootstrap;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.AccessTarget.CodeUnitAccessTarget;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/** Reglas de dependencia entre las capas y entre los bounded contexts. */
@AnalyzeClasses(
        packages = ArquitecturaTest.BASE,
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArquitecturaTest {

    static final String BASE = "{paquete}";

    private static final String ENTITIES = BASE + ".*.entities..";
    private static final String USECASES = BASE + ".*.usecases..";
    private static final String ADAPTERS = BASE + ".*.adapters..";
    private static final String FRAMEWORKS = BASE + ".*.frameworks..";
    private static final String BOOTSTRAP = BASE + ".bootstrap..";

    /** Lo que las capas internas pueden usar de Java: nada con archivos, red ni base de datos. */
    private static final String[] JAVA_PURO = {
        "java.lang..", "java.util..", "java.time..", "java.math..", "java.text.."
    };

    @ArchTest
    static final ArchRule cadaClaseEstaEnUnaCapa =
            classes()
                    .should()
                    .resideInAnyPackage(ENTITIES, USECASES, ADAPTERS, FRAMEWORKS, BOOTSTRAP)
                    .because("una clase fuera de las capas escapa a las demás reglas");

    @ArchTest
    static final ArchRule lasEntitiesSonPuras =
            classes()
                    .that()
                    .resideInAPackage(ENTITIES)
                    .should()
                    .onlyDependOnClassesThat(
                            resideInAnyPackage(ENTITIES)
                                    .or(resideInAnyPackage(JAVA_PURO))
                                    .or(tipoPrimitivo()))
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule losCasosDeUsoSoloConocenLasEntities =
            classes()
                    .that()
                    .resideInAPackage(USECASES)
                    .should()
                    .onlyDependOnClassesThat(
                            resideInAnyPackage(ENTITIES, USECASES)
                                    .or(resideInAnyPackage(JAVA_PURO))
                                    .or(tipoPrimitivo()))
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule lasCapasInternasNoLeenLaHoraNiElAzar =
            noClasses()
                    .that()
                    .resideInAnyPackage(ENTITIES, USECASES)
                    .should()
                    .accessTargetWhere(leeLaHoraOElAzar())
                    .allowEmptyShould(true)
                    .because("la hora y el azar entran como parámetro, así el test los controla");

    @ArchTest
    static final ArchRule losAdaptadoresSoloConocenLosCasosDeUso =
            noClasses()
                    .that()
                    .resideInAPackage(ADAPTERS)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(ENTITIES, FRAMEWORKS, BOOTSTRAP)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule losAdaptadoresNoUsanFrameworks =
            noClasses()
                    .that()
                    .resideInAPackage(ADAPTERS)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta..")
                    .allowEmptyShould(true)
                    .because("así se prueban sin arrancar nada");

    @ArchTest
    static final ArchRule losFrameworksNoConocenElArranque =
            noClasses()
                    .that()
                    .resideInAPackage(FRAMEWORKS)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(BOOTSTRAP)
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule losContextosSoloSeHablanPorSusCasosDeUso =
            classes()
                    .that()
                    .resideOutsideOfPackage(BOOTSTRAP)
                    .should(usarOtroContextoSoloDesdeUnGateway())
                    .allowEmptyShould(true)
                    .because("la traducción vive en un gateway del que consume");

    private static DescribedPredicate<JavaClass> tipoPrimitivo() {
        return DescribedPredicate.describe(
                "tipos primitivos", tipo -> tipo.getBaseComponentType().isPrimitive());
    }

    /** Ve las llamadas y las referencias a métodos, como {@code LocalDate::now}. */
    private static DescribedPredicate<JavaAccess<?>> leeLaHoraOElAzar() {
        return DescribedPredicate.describe(
                "lee la hora o el azar",
                acceso -> {
                    String clase = acceso.getTargetOwner().getName();
                    return switch (acceso.getName()) {
                        case "now" -> clase.startsWith("java.time.") && sinParametros(acceso);
                        case "randomUUID", "random", "currentTimeMillis", "nanoTime" ->
                                clase.startsWith("java.");
                        default ->
                                clase.equals("java.util.Random")
                                        || clase.equals("java.util.concurrent.ThreadLocalRandom");
                    };
                });
    }

    private static boolean sinParametros(JavaAccess<?> acceso) {
        return acceso.getTarget() instanceof CodeUnitAccessTarget metodo
                && metodo.getRawParameterTypes().isEmpty();
    }

    private static ArchCondition<JavaClass> usarOtroContextoSoloDesdeUnGateway() {
        return new ArchCondition<>(
                "usar otro contexto solo desde un gateway y por sus casos de uso") {
            @Override
            public void check(JavaClass clase, ConditionEvents eventos) {
                clase.getDirectDependenciesFromSelf().stream()
                        .filter(uso -> !permitido(clase, uso.getTargetClass()))
                        .forEach(
                                uso ->
                                        eventos.add(
                                                SimpleConditionEvent.violated(
                                                        clase, uso.getDescription())));
            }
        };
    }

    private static boolean permitido(JavaClass origen, JavaClass destino) {
        String contexto = parte(destino, 0);
        if (contexto.isEmpty() || contexto.equals(parte(origen, 0))) {
            return true;
        }
        if (contexto.equals("shared")) {
            return parte(destino, 1).equals("entities");
        }
        return parte(origen, 1).equals("adapters")
                && parte(origen, 2).equals("gateways")
                && parte(destino, 1).equals("usecases")
                && !parte(destino, 2).equals("ports");
    }

    /** Parte del paquete después del base: la 0 es el contexto y la 1, la capa. */
    private static String parte(JavaClass clase, int posicion) {
        String paquete = clase.getBaseComponentType().getPackageName();
        if (!paquete.startsWith(BASE + ".")) {
            return "";
        }
        String[] partes = paquete.substring(BASE.length() + 1).split("\\.");
        return posicion < partes.length ? partes[posicion] : "";
    }
}
