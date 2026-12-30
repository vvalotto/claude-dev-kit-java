# Guía de diseño: spring-rest

**Perfil:** `customizations/spring-rest.json` · **Patrón:** capas por funcionalidad, con el dominio en el centro (`web → domain ← data`)

> El perfil dice **qué piezas y rutas** se crean, y las convenciones HTTP (`api_conventions`); esta guía, **cómo se relacionan**. Si el `architecture_doc` del proyecto contradice una regla, manda ese documento.

## Estructura

```
{paquete}/
├── {Nombre}Application.java   arranque
├── config/                    configuración de Spring, si hace falta
└── {feature}/                 un paquete por funcionalidad
    ├── domain/                modelo, errores, servicio e interfaz del repositorio
    ├── data/                  entidad, Spring Data y el repositorio que implementa la interfaz
    └── web/                   controlador, cuerpos de pedidos y respuestas, errores HTTP
src/main/resources/
├── application.properties
└── db/migration/              cambios de las tablas, en orden
```

## Preparar un proyecto nuevo

1. `pom.xml`, a partir de `.claude/templates/maven/spring-pom.xml`, y no de `pom.xml`.
2. La clase `{Nombre}Application` con `@SpringBootApplication`, en el paquete base.
3. `ArquitecturaTest.java`, en el mismo paquete dentro de `src/test/java`, a partir de `.claude/templates/architecture/SpringRestTest.java.tpl`.
4. `application.properties` con esta base:

```properties
spring.datasource.url=jdbc:h2:file:./datos/{nombre}
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
spring.mvc.problemdetails.enabled=true
springdoc.swagger-ui.path=/swagger-ui.html
server.address=localhost
```

Agregá `datos/` a `.gitignore`. Sin `server.address`, cualquiera en la misma red puede usar la API.

## Dependencias permitidas

| Capa | Puede usar | No puede usar |
|---|---|---|
| `domain` | Java puro, `@Service` y `@Transactional` | el resto de Spring, JPA, `web`, `data` |
| `web` | `domain`, Spring MVC | `data`, JPA |
| `data` | `domain`, Spring Data, JPA | `web`, HTTP |
| arranque y `config` | todo | — |

`@Service` y `@Transactional` son la única concesión: son marcas que no cambian cómo se crea ni se prueba el servicio. Sin ellas, cada proyecto tendría que declarar a mano cada servicio y sus transacciones.

## Reglas

1. **El modelo valida sus datos** al construirse y lanza un error del dominio que nombra el campo. No se repite con `@Valid` en la web.
2. **La interfaz del repositorio es del dominio** y habla de modelos, no de entidades ni de `Page`.
3. **El controlador es delgado:** convierte el pedido, llama a un método del servicio y convierte la respuesta. Sin reglas ni `try`/`catch`.
4. **La API no expone modelos ni entidades.** Los cuerpos son `record` propios de `web`, así cambiar una tabla no cambia la API.
5. **La entidad JPA no sale de `data`** y su clase no es `public`.
6. **Las transacciones van en el servicio:** `@Transactional`, y `@Transactional(readOnly = true)` en las consultas.
7. **Lo que debe ser único lo asegura la base,** con una restricción. Consultar antes de guardar no alcanza con dos pedidos a la vez. El repositorio guarda con `saveAndFlush` y traduce el error a uno del dominio.
8. **Los errores del dominio se traducen a HTTP en un solo lugar,** el `error_handler`, como `ProblemDetail`. El detalle no incluye clases ni SQL.
9. **Las tablas cambian solo con una migración nueva.** `ddl-auto` queda en `validate`.
10. **Los objetos se reciben por el constructor.** Nada de `@Autowired` en atributos.
11. **El orden que ve una persona lo da el servicio,** con un `Collator`. El `ORDER BY` de muchas bases deja «Álvaro» después de «Zoe». Si la lista se pide por páginas, el orden tiene que darlo la base: configurá ahí el idioma.
12. **La hora entra como `Clock`,** declarado en `config`.

## Tests

| Qué | Cómo | Nombre |
|---|---|---|
| Modelo y servicio | JUnit sin Spring; el repositorio es un doble escrito a mano | `*Test` |
| Repositorio | `@DataJpaTest` con la base y las migraciones reales | `*IT` |
| Controlador | `@SpringBootTest` con `RestTestClient`: pasa por el servicio y la base reales | `*IT` |
| Escenarios | aplicación completa en un puerto libre, con `cucumber-spring` | `*BddTest` |

- Los tests usan una base en memoria: `spring.datasource.url=jdbc:h2:mem:tests` en `src/test/resources/application-test.properties`, con `@ActiveProfiles("test")`. Un `application.properties` en esa carpeta taparía al del programa.
- `@DataJpaTest` deshace cada test. Los que pasan por HTTP no: borran lo que hubo antes de cada caso.
- En los escenarios, `/swagger-ui.html` responde 302: la página está en la dirección del encabezado `Location`.
- No uses `@MockitoBean` para reemplazar código propio en un test de integración.

## Anti-patrones

- Un controlador que usa un `JpaRepository`.
- `@Entity` en el modelo, o devolver una entidad como JSON.
- Un servicio que solo existe para llamar a otro servicio.
- `ddl-auto=update`.
- `ResponseEntity<?>` o un `Map` como cuerpo.

## Cómo verificar

`ArquitecturaTest` comprueba la tabla de dependencias y que las funcionalidades no se usen en círculo. Corre con `.claude/kit test unit`, sin arrancar Spring. Si falla, el código está mal ubicado: corregilo. No borres ni aflojes una regla.

El resto se revisa por lectura. Estos comandos deben dar vacío:

```bash
# Regla 5: entidades e interfaces de Spring Data públicas
grep -rnE "^public (class|interface) \w+(Entity|JpaRepository)" src/main/java
# Regla 9: Hibernate no crea ni cambia tablas
grep -rnE "ddl-auto *= *(update|create)" src/main/resources
# Regla 10: atributos con @Autowired
grep -rn -A1 "@Autowired" src/main/java
```
