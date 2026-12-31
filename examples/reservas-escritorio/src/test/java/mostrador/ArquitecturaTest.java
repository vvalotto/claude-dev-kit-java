package mostrador;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Reglas de dependencia entre la ventana, lo que decide y el negocio. */
@AnalyzeClasses(
        packages = ArquitecturaTest.BASE,
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArquitecturaTest {

    static final String BASE = "mostrador";

    private static final String APP = BASE + ".app..";
    private static final String UI = BASE + ".ui..";
    private static final String EVENTS = BASE + ".ui.events..";
    private static final String TASKS = BASE + ".ui.tasks..";
    private static final String DOMAIN = BASE + ".domain..";
    private static final String DATA = BASE + ".data..";
    private static final String NEGOCIO = "club.reservas";
    private static final String VISTA = ".*View(\\$.*)?";
    private static final String CONTROLADOR = ".*Controller(\\$.*)?";

    @ArchTest
    static final ArchRule cadaClaseEstaEnUnaCapa =
            classes()
                    .should()
                    .resideInAnyPackage(APP, UI, DOMAIN, DATA)
                    .because("fuera de una capa, las demás reglas no la controlan");

    @ArchTest
    static final ArchRule soloLasVistasYAppUsanJavaFx =
            noClasses()
                    .that()
                    .resideOutsideOfPackage(APP)
                    .and()
                    .haveNameNotMatching(VISTA)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("javafx..")
                    .because("lo que decide se prueba sin abrir una ventana");

    @ArchTest
    static final ArchRule lasVistasSoloDibujan =
            noClasses()
                    .that()
                    .haveNameMatching(VISTA)
                    .should()
                    .dependOnClassesThat(
                            resideInAnyPackage(NEGOCIO + "..", DOMAIN, DATA, TASKS))
                    .orShould()
                    .dependOnClassesThat()
                    .haveNameMatching(CONTROLADOR)
                    .because("la vista muestra el modelo y avisa qué hizo la persona");

    @ArchTest
    static final ArchRule soloAppConoceLasVistas =
            noClasses()
                    .that()
                    .resideOutsideOfPackage(APP)
                    .and()
                    .haveNameNotMatching(VISTA)
                    .should()
                    .dependOnClassesThat()
                    .haveNameMatching(VISTA)
                    .because("app conecta cada vista con su controlador");

    @ArchTest
    static final ArchRule losPanelesNoSeConocen =
            slices()
                    .matching(BASE + ".ui.(*)..")
                    .should()
                    .notDependOnEachOther()
                    .ignoreDependency(alwaysTrue(), resideInAnyPackage(EVENTS, TASKS))
                    .because("se comunican por ui.events");

    @ArchTest
    static final ArchRule elNegocioNoConoceLaVentana =
            noClasses()
                    .that()
                    .resideInAnyPackage(DOMAIN, DATA)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(UI, APP)
                    .because("las reglas sirven también para otra interfaz")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule elDominioNoConoceLosDatos =
            noClasses()
                    .that()
                    .resideInAnyPackage(DOMAIN, UI)
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage(DATA)
                    .because("app elige dónde se guarda")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule nadieConoceApp =
            noClasses()
                    .that()
                    .resideOutsideOfPackage(APP)
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage(APP);

    @ArchTest
    static final ArchRule delNegocioSoloSeUsaSuApi =
            noClasses()
                    .that()
                    .resideOutsideOfPackage(APP)
                    .should()
                    .dependOnClassesThat(
                            resideInAPackage(NEGOCIO + "..")
                                    .and(resideOutsideOfPackage(NEGOCIO + ".api..")))
                    .because("solo app conecta las piezas del negocio");
}
