# Guía de diseño: clean-architecture-bc

**Perfil:** `customizations/clean-architecture-bc.json` · **Patrón:** Clean Architecture, organizada por *bounded context*

> El perfil dice **qué piezas y rutas** se crean; esta guía, **cómo se relacionan**. Si el `architecture_doc` del proyecto contradice una regla, manda ese documento. Los nombres del negocio salen del glosario del proyecto: no se inventan ni se traducen.

## Estructura

```
{paquete}/
├── shared/entities/          tipos que comparten los contextos; aparece cuando dos lo necesitan
├── {bc}/
│   ├── entities/             reglas del negocio, value objects y sus excepciones
│   ├── usecases/             una clase por operación, con su Input y su Output
│   │   └── ports/            lo que los casos de uso necesitan de afuera
│   ├── adapters/
│   │   ├── controllers/      del pedido externo al Input, y del Output a la respuesta
│   │   └── gateways/         servicios externos y otros contextos
│   └── frameworks/
│       ├── persistence/      repositorios y tablas
│       └── web/              rutas HTTP
└── bootstrap/                main: elige los adaptadores y los conecta
```

**El paquete no cambia con la división en módulos.** Lo que cambia es la carpeta que lo contiene: `module_layouts.options.{division}.modules` del perfil la indica para cada capa (`layer`), y `module_dependencies`, qué módulos usa cada uno.

## Diferencias con `hexagonal-ddd-bc`

Las dos protegen las reglas del negocio de la tecnología. Cambia quién es dueño de cada cosa:

| | `clean-architecture-bc` | `hexagonal-ddd-bc` |
|---|---|---|
| Los puertos son de | el caso de uso que los necesita | el dominio |
| El centro se organiza por | entities, sin exigir agregados | agregados, con sus invariantes |
| Las operaciones | un caso de uso, con `Input` y `Output` | comandos y consultas separados |
| Entre la red y el caso de uso | dos piezas: router y controller | una: la `api` |

Conviene esta cuando lo que más cambia son los canales y servicios de afuera. Conviene la hexagonal cuando lo difícil son las reglas y su consistencia.

## Preparar un proyecto nuevo

Antes de la primera historia hacen falta el `pom.xml` de la raíz y el módulo `bootstrap`:

1. `pom.xml` de la raíz, a partir de `.claude/templates/maven/pom.xml`, con `<packaging>pom</packaging>` y `<modules>`.
2. `bootstrap/pom.xml`, a partir de `.claude/templates/maven/module-pom.xml`. Lleva la dependencia de ArchUnit, que no va en ningún otro.
3. En `bootstrap`, la clase con `main` y `ArquitecturaTest.java`, a partir de `.claude/templates/architecture/CleanArchitectureTest.java.tpl`.

Los módulos de cada contexto los crea la primera tarea del plan que los necesita. `shared` también: con un solo contexto no hace falta, y las dependencias hacia él se omiten.

**Con Spring Boot,** que el perfil no exige:

- En la raíz, dentro de `dependencyManagement` y después de las otras, la lista de versiones `spring-boot-dependencies`. No como `<parent>`.
- Los *starters* van en el módulo de `frameworks`. Los demás no los necesitan.
- `<maven.compiler.parameters>true</maven.compiler.parameters>` en la raíz: Spring lee los nombres de los parámetros.
- `bootstrap` crea los casos de uso, controllers y gateways con `@Bean`. No llevan `@Service` ni `@Component`.
- `spring-boot-maven-plugin` va en `bootstrap`, con la ejecución `repackage`. Ahí mismo, `maven-failsafe-plugin` lleva `<classesDirectory>${project.build.outputDirectory}</classesDirectory>`: sin eso, los `*IT` no encuentran las clases.
- La clase con `main` lleva `@SpringBootApplication(scanBasePackages = "{paquete}")` y `@AutoConfigurationPackage(basePackages = "{paquete}")`: las tablas y las rutas están en otros módulos.
- Para usarlo: `./mvnw package` y `java -jar bootstrap/target/bootstrap-{versión}.jar`.

## Regla de dependencia

El código apunta siempre hacia adentro. Una capa interna no nombra nada de una externa.

| Capa | Puede usar | No puede usar |
|---|---|---|
| `entities` | sus propias clases, `shared.entities` y Java puro (`java.lang`, `java.util`, `java.time`, `java.math`, `java.text`) | las demás capas, frameworks, archivos, red, base de datos |
| `usecases` | `entities`, `shared.entities` y Java puro | ídem |
| `adapters` | `usecases` y Java | `entities`, `frameworks`, `bootstrap`, Spring y Jakarta |
| `frameworks` | todas las internas y la biblioteca del recurso | `bootstrap` |
| `bootstrap` | todo | — |

## Reglas

1. **Las entities cuidan sus invariantes** y cambian con métodos del lenguaje del negocio (`suscripcion.cancelar(fecha)`), nunca con setters. La hora y los identificadores entran como parámetro.
2. **Los value objects son `record`** y se validan en el constructor compacto. Las colecciones que reciben se copian con `List.copyOf`.
3. **Las excepciones del negocio** son propias, no comprobadas, y viven en `entities`. Las que dependen de lo guardado (no existe, ya existe) viven en `usecases`.
4. **Un caso de uso es una clase** con un método `ejecutar(Input)` que devuelve un `Output`. Los dos son `record` definidos adentro de esa clase, con textos, números y fechas.
5. **Una entity no sale del caso de uso,** salvo hacia un repositorio.
6. **Los puertos nacen de lo que necesita el caso de uso,** en su lenguaje (`Suscripciones`, `Avisos`) y sin sufijos técnicos.
    - El de persistencia recibe y devuelve entities: lo implementa `frameworks`, que puede verlas.
    - El de un servicio externo recibe datos simples: lo implementa `adapters`, que no puede.
7. **El contrato del puerto dice qué pasa si otro programa guardó antes.** Que el caso de uso lo haya comprobado no alcanza cuando dos lo hacen a la vez. La base lo asegura, con una restricción o un cambio condicionado, y el repositorio traduce ese error a la excepción del puerto.
8. **Si falla un servicio externo, decide el caso de uso,** no el gateway. El plan dice si la operación se deshace, se reintenta o sigue.
9. **El controller es delgado:** arma el `Input`, llama al caso de uso y traduce el `Output`. Sin reglas y sin HTTP.
10. **El router solo conoce HTTP:** rutas, códigos de estado y documentación. Delega en el controller y traduce las excepciones.
11. **Dónde va cada implementación de un puerto:** guardar datos, en `frameworks/persistence`; un servicio externo u otro contexto, en `adapters/gateways`. Si el servicio obliga a usar un framework, en `frameworks`.
12. **La tabla no es la entity.** El modelo de JPA no es `public` y el repositorio lo traduce.
13. **Entre contextos se habla por un puerto.** Lo implementa un gateway del que consume, que llama a un caso de uso del otro. Maven no admite que dos contextos se usen mutuamente: si hace falta, el segundo gateway va en `bootstrap`.
14. **Los objetos se conectan solo en `bootstrap`.**

## Clases base

El perfil no exige ninguna, ni una interfaz `UseCase<I, O>`. Si el proyecto define una, usala. No la crees para una sola clase.

## Anti-patrones

- La clase de una tabla o el cuerpo de un pedido HTTP usados como entity.
- Un caso de uso que llama a otro para reutilizarlo: lo común va a una entity.
- Reglas en el router, el controller o el repositorio.
- Un puerto por tabla, o con nombres de la tecnología.
- Entities que son solo datos, con toda la lógica en los casos de uso.

## Cómo verificar

`ArquitecturaTest`, en `bootstrap`, comprueba la tabla de dependencias y la regla 13. Corre con `.claude/kit test unit`, sin `--module`, al cerrar cada tarea:

- Si falla, el código está mal ubicado: corregilo. No borres ni aflojes una regla.
- Con un módulo por capa, el compilador ya impide que una capa interna use a una externa. No impide que `adapters` vea las `entities`, porque `usecases` las usa.
- No ve las constantes que el compilador copia (`static final` de texto o número).

El resto se revisa por lectura. Este comando debe dar vacío:

```bash
# Regla 1: setters en las entities
grep -rnE "public void set[A-Z]" --include=*.java . | grep "/src/main/java/.*/entities/"
```

Las dependencias entre archivos se ven con `.claude/kit edges {US_ID}`.
