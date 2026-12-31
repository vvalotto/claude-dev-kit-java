# Guía de diseño: hexagonal-ddd-bc

**Perfil:** `customizations/hexagonal-ddd-bc.json` · **Patrón:** hexagonal con DDD, organizado por *bounded context*

> El perfil dice **qué piezas y rutas** se crean; esta guía, **cómo se relacionan**. Si el `architecture_doc` del proyecto contradice una regla, manda ese documento. Los nombres del dominio salen del glosario del proyecto: no se inventan ni se traducen.

## Estructura

```
{paquete}/
├── shared/domain/            tipos que comparten los contextos; aparece cuando dos lo necesitan
├── {bc}/
│   ├── domain/{agregado}/    agregado, entidades, value objects, eventos y puertos
│   ├── application/command/  comandos y sus handlers
│   ├── application/query/    consultas, respuestas y sus handlers
│   ├── infrastructure/       repositorios (persistence/) y traductores a otros contextos (acl/)
│   └── api/                  entrada al contexto
└── bootstrap/                main: crea los adaptadores y los conecta
```

- **Un paquete por agregado**, no uno por tipo de pieza. Así las entidades hijas quedan sin `public` y el compilador impide usarlas desde afuera.
- **El paquete no cambia con la división en módulos.** Lo que cambia es la carpeta que lo contiene: `module_layouts.options.{division}.modules` del perfil la indica para cada capa (`layer`), y `module_dependencies`, qué módulos usa cada uno.

## Preparar un proyecto nuevo

Antes de la primera historia hacen falta el `pom.xml` de la raíz y el módulo `bootstrap`:

1. `pom.xml` de la raíz, a partir de `.claude/templates/maven/pom.xml`, con `<packaging>pom</packaging>` y `<modules>`.
2. `bootstrap/pom.xml`, a partir de `.claude/templates/maven/module-pom.xml`. Lleva la dependencia de ArchUnit, que no va en ningún otro.
3. En `bootstrap`, la clase con `main` (vacía por ahora) y `ArquitecturaTest.java`, a partir de `.claude/templates/architecture/HexagonalTest.java.tpl`.

Los módulos de cada contexto los crea la primera tarea del plan de la historia que los necesita. `shared` también: con un solo contexto no hace falta, y las dependencias hacia él se omiten.

## Dependencias permitidas

| Capa | Puede usar | No puede usar |
|---|---|---|
| `domain` | su propio `domain`, `shared.domain` y Java puro (`java.lang`, `java.util`, `java.time`, `java.math`, `java.text`) | las demás capas, frameworks, archivos, red, base de datos |
| `application` | `domain`, `shared.domain` | `infrastructure`, `api`, `bootstrap` |
| `infrastructure` | `domain`, `application`, la biblioteca del recurso y la `api` de otro contexto | `bootstrap`, el `domain` de otro contexto |
| `api` | `application` | `domain`, `infrastructure`, `bootstrap` |
| `bootstrap` | todo | — |

## Reglas

1. **El dominio es puro.** La hora entra como `Instant` o `Clock`, y los identificadores nuevos, como parámetro.
2. **El agregado es la unidad de consistencia.** Un handler de comando modifica un solo agregado. Si una regla compara varias instancias, el agregado es quien las conoce a todas: «dos reservas no se superponen» la cuida la agenda del día, no la reserva.
3. **Los invariantes viven en el agregado.** Su estado cambia con métodos del lenguaje del negocio (`reserva.cancelar(motivo)`), nunca con setters.
4. **Los agregados se nombran por su identificador**, con un value object (`SocioId`), no por objeto.
5. **Los value objects son `record`** y se validan en el constructor compacto. Las colecciones que reciben se copian con `List.copyOf`.
6. **Las entidades hijas** solo se alcanzan por el agregado, y su clase no es `public`. Si la pieza no cambia ni tiene comportamiento, es un value object: un `record` público, que el repositorio puede volver a crear.
7. **Los servicios de dominio** no guardan estado ni conocen recursos.
8. **Los eventos** son `record`, se nombran en pasado y los acumula el agregado. Los publica el handler, después de guardar.
9. **Un handler de comando es un caso de uso:** cargar, invocar al agregado, guardar, publicar. Sin reglas de negocio.
10. **Un handler de consulta no cambia nada** y devuelve un `record` propio de `application/query`, no el agregado.
11. **Los puertos son interfaces del dominio** y nacen de lo que él necesita. Se nombran en su lenguaje (`Reservas`, `SociosActivos`), sin sufijos técnicos.
    El contrato dice qué pasa si otro programa guardó antes: que un invariante se cumpla en el agregado no alcanza cuando dos lo cargan a la vez. La base lo asegura, con una restricción o un número de versión, y el repositorio traduce ese error a uno del dominio.
    El agregado dice qué piezas son nuevas; el repositorio no lo deduce comparando si son iguales, porque dos personas pueden pedir lo mismo.
12. **Entre contextos se habla por un puerto.** Lo implementa un traductor en `infrastructure/acl` del que consume, que usa solo la `api` del otro; su módulo declara esa dependencia. Maven no admite que dos contextos se usen mutuamente: si hace falta, el segundo traductor va en `bootstrap`.
13. **Los errores del negocio son excepciones propias** y no comprobadas. La `api` no conoce el dominio, así que el handler los convierte en un resultado o en una excepción de `application`, con la original como causa. En el plan, cada excepción va en la tarea del primer componente que la lanza.
14. **Los objetos se conectan solo en `bootstrap`.** Ninguna otra capa hace `new` de un adaptador.
15. **Event Sourcing o estado directo** lo define el `architecture_doc` para cada contexto y queda anotado en el plan. Sin indicación, el agregado guarda su estado.

## Clases base

El perfil no exige ninguna. Si el proyecto define una en `shared.domain` (por ejemplo `EventoDeDominio`), usala. No la crees para una sola clase.

## Anti-patrones

- Anotaciones de persistencia o de un framework en un agregado.
- Reglas de negocio en un handler, un repositorio o la `api`.
- Un agregado con getters y setters para todo, y la lógica en un `Service`.
- Un agregado que carga o modifica a otro.
- Un repositorio por tabla en lugar de uno por agregado.
- `shared` como lugar para lo que no se sabe dónde va.

## Cómo verificar

`ArquitecturaTest`, en `bootstrap`, comprueba las reglas 1, 12 y la tabla de dependencias. Corre con `.claude/kit test unit`, sin `--module`, al cerrar cada tarea:

- Si falla, el código está mal ubicado: corregilo. No borres ni aflojes una regla.
- Con un módulo por capa, el compilador ya impide algunas dependencias. No todas: Maven le deja ver a `api` las clases de `domain`, porque `application` las usa.
- No ve las constantes que el compilador copia (`static final` de texto o número).

El resto se revisa por lectura. Estos comandos deben dar vacío:

```bash
# Regla 3: setters en el dominio
grep -rnE "public void set[A-Z]" --include=*.java . | grep "/src/main/java/.*/domain/"
# Regla 14: adaptadores creados fuera de bootstrap
grep -rnE "new [A-Za-z]+(Jdbc|Jpa|EnMemoria|EnArchivo|Http)\(" --include=*.java . | grep "/src/main/java/" | grep -v "/bootstrap/"
```

Las dependencias entre archivos se ven con `.claude/kit edges {US_ID}`.
