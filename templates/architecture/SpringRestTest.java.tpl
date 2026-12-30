// Plantilla: reglas de capas de una API con Spring. Hay una sola por proyecto.
//
// Va en el paquete base: src/test/java/{ruta del paquete}/ArquitecturaTest.java
//
// - {paquete} es el paquete base del proyecto, donde está la clase con @SpringBootApplication.
// - El final «Test» hace que `kit test unit` la ejecute al cerrar cada tarea. No arranca Spring.
// - `allowEmptyShould(true)` deja pasar una regla mientras su capa no tiene clases.
// - Una regla no se borra ni se afloja para que pase una historia: se corrige el código.
// - Estos comentarios se borran.

package {paquete};

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.name;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Reglas de dependencia entre la web, el dominio y los datos. */
@AnalyzeClasses(
        packages = ArquitecturaTest.BASE,
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArquitecturaTest {

    static final String BASE = "{paquete}";

    private static final String DOMAIN = BASE + ".*.domain..";
    private static final String WEB = BASE + ".*.web..";
    private static final String DATA = BASE + ".*.data..";

    @ArchTest
    static final ArchRule cadaClaseEstaEnUnaCapa =
            classes()
                    .should()
                    .resideInAnyPackage(BASE, BASE + ".config..", DOMAIN, WEB, DATA)
                    .because("fuera de una capa, las demás reglas no la controlan");

    @ArchTest
    static final ArchRule elDominioNoConoceElFramework =
            classes()
                    .that()
                    .resideInAPackage(DOMAIN)
                    .should()
                    .onlyDependOnClassesThat(
                            resideInAnyPackage(
                                            DOMAIN,
                                            "java.lang..",
                                            "java.util..",
                                            "java.time..",
                                            "java.math..",
                                            "java.text..")
                                    .or(name("org.springframework.stereotype.Service"))
                                    .or(resideInAnyPackage(
                                            "org.springframework.transaction.annotation")))
                    .because("las reglas del negocio se prueban sin arrancar Spring ni la base")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule laWebNoConoceLosDatos =
            noClasses()
                    .that()
                    .resideInAPackage(WEB)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            DATA, "jakarta.persistence..", "org.springframework.data..")
                    .because("la web pide las cosas al servicio del dominio")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule losDatosNoConocenLaWeb =
            noClasses()
                    .that()
                    .resideInAPackage(DATA)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            WEB, "org.springframework.web..", "org.springframework.http..")
                    .because("los datos no saben quién los pide")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule lasFuncionalidadesNoSeUsanEnCirculo =
            slices()
                    .matching(BASE + ".(*)..")
                    .should()
                    .beFreeOfCycles()
                    .allowEmptyShould(true);
}
