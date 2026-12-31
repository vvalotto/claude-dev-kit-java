# Guía de diseño: spring-webapp

**Perfil:** `customizations/spring-webapp.json` · **Patrón:** páginas armadas en el servidor con Thymeleaf; las pantallas le piden todo al negocio

> El perfil dice **qué piezas y rutas** se crean, y las convenciones de las rutas (`web_conventions`); esta guía, **cómo se relacionan**. Si el `architecture_doc` del proyecto contradice una regla, manda ese documento.

## Dónde están las reglas del negocio

Las pantallas no las tienen. Hay dos lugares posibles, y la Fase 2 anota cuál en el plan:

| Caso | Qué usa la página | Qué se crea acá |
|---|---|---|
| En un módulo aparte, por ejemplo uno hecho con `hexagonal-ddd-bc` | la `api` de ese módulo | solo la web; `config` conecta las piezas del módulo |
| En este proyecto | el servicio de `{feature}/domain` | también `domain` y `data`, con las reglas de `.claude/skills/implement-us/guides/spring-rest.md` |

Si el negocio está detrás de una API remota, es el segundo caso: un puerto en `domain` y su implementación en `data`, con un tiempo máximo de espera.

## Estructura

```
{paquete}/
├── {Nombre}Application.java   arranque
├── config/                    conecta el negocio, el reloj y la seguridad
└── {feature}/                 un paquete por funcionalidad
    ├── web/                   controlador, formularios y lo que se muestra
    ├── domain/                solo si las reglas están en este proyecto
    └── data/                  ídem
src/main/resources/
├── application.properties
├── static/css/estilos.css
└── templates/
    ├── layout.html            lo que comparten las páginas
    ├── error/                 404.html, 4xx.html y 5xx.html
    └── {feature}/             las páginas
```

## Preparar un proyecto nuevo

1. `pom.xml`, a partir de `.claude/templates/maven/spring-webapp-pom.xml`, y no de `pom.xml`. Borrá el bloque del caso que no aplica.
2. La clase `{Nombre}Application` con `@SpringBootApplication`, en el paquete base.
3. `ArquitecturaTest.java`, en el mismo paquete dentro de `src/test/java`, a partir de `.claude/templates/architecture/SpringWebappTest.java.tpl`.
4. `application.properties`, con estas líneas mientras el sitio no pida usuario:

```properties
# Solo se puede usar desde esta computadora.
server.address=localhost
spring.web.locale=es
spring.web.locale-resolver=fixed
# Evita que Spring invente una contraseña y la muestre al arrancar.
spring.autoconfigure.exclude=org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration
```

5. `config/SeguridadConfig.java`. Sin ella, Spring Security pide una contraseña en todas las páginas:

```java
@Bean
SecurityFilterChain seguridad(HttpSecurity http) {
    String politica = "default-src 'self'; form-action 'self'; base-uri 'none'";
    return http.authorizeHttpRequests(pedidos -> pedidos.anyRequest().permitAll())
            .headers(h -> h.contentSecurityPolicy(p -> p.policyDirectives(politica)))
            .build();
}
```

6. `layout.html` recibe el título y el contenido, y cada página los pasa:

```html
<!-- layout.html -->
<html lang="es" xmlns:th="http://www.thymeleaf.org" th:fragment="pagina(titulo, contenido)">
  ... <title th:text="${titulo}"></title> ... <main><th:block th:replace="${contenido}"/></main>
<!-- reservas/inicio.html -->
<html xmlns:th="http://www.thymeleaf.org" th:replace="~{layout :: pagina('Horarios', ~{::section})}">
```

Si las reglas están en otro proyecto Maven, hay que instalarlo antes de compilar este, con `./mvnw install` en su carpeta. Anotalo en el `README.md`. Si es un módulo del mismo proyecto, no hace falta.

## Dependencias permitidas

| Capa | Puede usar | No puede usar |
|---|---|---|
| `web` | la `api` del negocio o `domain`, Spring MVC | `data`, JPA, el resto del módulo del negocio |
| `config` y arranque | todo | — |
| `domain` y `data` | lo mismo que en `spring-rest` | — |

## Reglas

1. **El controlador es delgado:** pide al negocio y elige la página o la redirección. Sin reglas.
2. **Las reglas no se copian en la pantalla.** Una página puede no ofrecer un horario ocupado, pero quien lo rechaza es el negocio: otra persona pudo reservarlo después de abrir la página.
3. **Después de un `POST` correcto se redirige.** Si no, recargar la página repite el pedido.
4. **Si el negocio rechaza el formulario,** se muestra otra vez con el motivo y lo que la persona había escrito, y el código 422.
5. **Los formularios son `record` de textos.** Lo que llega se le pasa al negocio, que es quien valida. `required` o `type="date"` en el HTML ayudan, pero no reemplazan esa validación.
6. **Todo formulario que cambia algo usa `method="post"` y `th:action`.** Así Thymeleaf agrega la protección CSRF. No se desactiva.
7. **Nada de `th:utext` ni `[(...)]` con datos:** muestran como HTML lo que escribió otra persona. Se usa `th:text`.
8. **Las direcciones se escriben con `@{...}`,** con los datos como parámetros: `@{/reservas/{numero}(numero=${numero})}`. Lo que escribe una persona, como una búsqueda, viaja en un parámetro (`/reservas?numero=...`) y no en la ruta: Spring Security rechaza las rutas con «%» o «/».
9. **Dar formato, agrupar y ordenar** se hace en una clase de `web` sin Spring (`view_model`), con su test unitario. La página solo recorre y muestra. Los métodos que usa la página son `public`: Thymeleaf no ve los demás.
10. **Todas las páginas usan `layout.html`.** Los estilos van en `estilos.css`, sin `style=` ni `<script>` en las páginas: la política de seguridad los bloquea.
11. **Se puede usar con teclado y con lector de pantalla:** cada campo tiene su `<label>`, el error lleva `role="alert"`, y el color no es la única señal.
12. **Funciona sin JavaScript.** Si una historia lo necesita, va en un archivo de `static/js/`, y sus criterios se anotan en `## Verificación manual`.
13. **La hora entra como `Clock`,** declarado en `config`.
14. **Lo configurable va en un `record` con `@ConfigurationProperties`** (`settings`), que valida sus datos. La clase de arranque lleva `@ConfigurationPropertiesScan`.

## Tests

| Qué | Cómo | Nombre |
|---|---|---|
| `view_model` | JUnit sin Spring | `*Test` |
| Controlador y páginas | `@SpringBootTest` en un puerto libre, con HtmlUnit: código, redirección y lo que se ve | `*IT` |
| Escenarios | aplicación completa en un puerto libre, con HtmlUnit | `*BddTest` |

- **HtmlUnit completa el formulario de la página real.** Si un campo cambia de nombre, el test falla. Buscá por lo que ve la persona: la etiqueta, el texto del botón o del enlace.
- Los tests usan su propia base o archivo, que se vacía antes de cada caso. Nunca los datos del programa.
- HtmlUnit 5.6.0 lee «12:00» como «00:00» en un campo `type="time"`. Usá otra hora.
- Hacé un caso sin el dato de CSRF, con `RestClient`: responde 403.
- En las búsquedas, probá con «100%» y «a/b».
- Hacé un caso con `<b>` en un dato: se tiene que ver escrito, no en negrita.
- El aspecto no se prueba con estos tests: se mira en el navegador, también con la ventana angosta.

## Anti-patrones

- Una regla del negocio en un `th:if`.
- Llamar a la API de este mismo proyecto por HTTP desde el controlador.
- `Model` con entidades JPA.
- Un `GET` que cambia datos.

## Cómo verificar

`ArquitecturaTest` comprueba la tabla de dependencias. Corre con `.claude/kit test unit`, sin arrancar Spring. Si falla, el código está mal ubicado: corregilo. No borres ni aflojes una regla.

El resto se revisa por lectura. Estos comandos deben dar vacío:

```bash
# Regla 6: protección CSRF desactivada, o formularios sin ella
grep -rnE "csrf.*(disable|ignoring)" src/main/java
grep -rniE "<form[^>]*method=.post" src/main/resources/templates | grep -v "th:action"
# Regla 7: datos mostrados como HTML
grep -rnE "th:utext|\[\(" src/main/resources/templates
# Regla 10: estilos o programas dentro de la página
grep -rnE "style=|<script>" src/main/resources/templates
```
