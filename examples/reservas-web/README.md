# Reservas del club en la web

Un sitio para ver los horarios de las canchas y reservar desde el navegador, hecho con Spring Boot y Thymeleaf. Las reglas no están acá: usa el módulo de reservas del ejemplo [reservas-hexagonal](../reservas-hexagonal/README.md).

## Uso

Hace falta Java 21 o posterior. Maven se descarga solo. La primera vez, y cada vez que cambie el módulo de reservas, hay que instalarlo: Maven lo copia a una carpeta de esta computadora, de donde lo toma el sitio.

```bash
(cd ../reservas-hexagonal && ./mvnw install -pl reservas -am -DskipTests)
./mvnw spring-boot:run
```

Cuando la terminal muestre `Started SitioApplication`, abrí <http://localhost:8080>. La terminal queda ocupada mientras funciona; se termina con Ctrl+C.

1. Elegí la cancha y el día, y tocá **Ver horarios**.
2. En una hora libre, tocá **Reservar**, escribí el nombre y confirmá.
3. Guardá el número: sirve en **Consultar una reserva**.

Las reservas quedan en `reservas.txt`. Para empezar de cero, cerrá el sitio y borrá ese archivo. Para usar las mismas reservas que la terminal, agregá al comando `-Dspring-boot.run.arguments=--club.archivo=../reservas-hexagonal/reservas.txt`. También puede usar PostgreSQL, con la variable `CLUB_DB` que explica aquel ejemplo.

El sitio no pide usuario: por eso solo responde a esta computadora. Si el puerto 8080 está ocupado: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

## Configuración

En `src/main/resources/application.properties`:

| Clave | Qué define |
| --- | --- |
| `club.canchas` | Las canchas, separadas por comas |
| `club.abre`, `club.cierra` | A qué hora abre y cierra el club, de 0 a 23 |
| `club.archivo` | Dónde se guardan las reservas |

## Tests

`./mvnw verify` corre todos. Usan un archivo propio, con la fecha fija, y no tocan `reservas.txt`. Los escenarios abren las páginas y completan los formularios con HtmlUnit, un navegador sin pantalla.

## Estructura

| Carpeta | Qué contiene |
| --- | --- |
| `sitio/config` | Conecta el módulo de reservas, el reloj y la seguridad |
| `sitio/reservas/web` | Las rutas y lo que se muestra |
| `src/main/resources/templates` | Las páginas |

`ArquitecturaTest` controla que las páginas usen solo la entrada del módulo, `club.reservas.api`, y nada de su interior.

## Cómo se hizo

Es el ejemplo del perfil `spring-webapp` de [claude-dev-kit-java](../../README.md). La historia [US-001](docs/user-stories/US-001.md) pasó por las diez fases de `/implement-us`:

| Fase | Artefacto |
| --- | --- |
| 0 y 2 | [Contexto](docs/plans/US-001-context.md) y [plan](docs/plans/US-001-plan.md) |
| 1 y 6 | [Escenarios](src/test/resources/features/US-001-reservar-desde-el-navegador.feature) |
| 3 a 5 | [Diseño de los tests](docs/plans/US-001-test-design.md) |
| 7 | [Informe de calidad](quality/reports/US-001-quality.json) |
| 9 | [Reporte final](docs/reports/US-001-report.md) |

Las fases las siguió Claude, sin una persona que aprobara. Para probar el kit, escribí una historia nueva en `docs/user-stories/`. Compilá el kit, instalalo en esta carpeta y abrí Claude Code acá:

```bash
java -jar ../../target/kit.jar install --profile spring-webapp
claude
```

Después, en Claude Code: `/implement-us US-002`.
