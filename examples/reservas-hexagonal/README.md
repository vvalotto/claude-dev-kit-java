# Reservas del club

Reserva de recursos de un club, como una cancha, por línea de comandos. Es un proyecto Maven de varios módulos, con DDD y arquitectura hexagonal, y sin framework.

| Comando | Qué hace |
| --- | --- |
| `reservar recurso fecha desde hasta nombre` | Reserva si el horario está libre y muestra su código, como `ANA-1` |
| `ver código` | Muestra el recurso, la fecha, el horario y el nombre |
| `agenda recurso fecha` | Muestra los horarios ocupados de ese día, con el código y el nombre de quien reservó |

Termina con código 0 si salió bien y 1 si hubo un error.

Las reservas se guardan en `reservas.txt`, en la carpeta donde se ejecuta. Para compartirlas entre varias computadoras, poné en la variable de entorno `CLUB_DB` la dirección de una base PostgreSQL 13 o posterior: `jdbc:postgresql://servidor/club?user=club&password=...`. El programa crea la tabla la primera vez.

## Uso

Hace falta Java 21 o posterior. Maven se descarga solo.

```bash
./mvnw package -DskipTests dependency:copy-dependencies -DincludeScope=runtime
java -cp "bootstrap/target/*:bootstrap/target/dependency/*" club.bootstrap.Club reservar cancha-1 2027-03-15 10:00 11:00 Ana
```

En Windows, los dos elementos de `-cp` se separan con `;`.

## Tests

`./mvnw verify` corre todos. Los de la base usan un PostgreSQL real: Maven lo descarga la primera vez, y los tests lo arrancan y lo apagan. No hace falta instalarlo ni tener Docker.

## Estructura

| Carpeta | Qué contiene |
| --- | --- |
| `reservas/…/domain/agenda` | Las reglas: `Agenda` reúne las reservas de un recurso en un día e impide que se superpongan |
| `reservas/…/application` | Los casos de uso: `CrearReservaHandler`, `VerReservaHandler` y `VerAgendaHandler` |
| `reservas/…/infrastructure` | `AgendasEnArchivo` y `AgendasPostgres`, los dos lugares donde se pueden guardar las reservas |
| `reservas/…/api` | `ReservasApi`, la entrada al contexto |
| `bootstrap` | `Club`, que conecta todo, y `ArquitecturaTest`, que controla las capas |

`ArquitecturaTest` corre con los demás tests. Para verlo actuar, usá `java.time.LocalDate.now()` en `Agenda` y ejecutá `./mvnw test`: termina con error y dice qué regla se violó.

## Cómo se hizo

Es el ejemplo del perfil `hexagonal-ddd-bc` de [claude-dev-kit-java](../../README.md). Las historias [US-001](docs/user-stories/US-001.md), [US-002](docs/user-stories/US-002.md), [US-003](docs/user-stories/US-003.md) y [US-004](docs/user-stories/US-004.md) pasaron por las diez fases de `/implement-us`:

| Fase | Artefacto |
| --- | --- |
| 0 y 2 | Contexto ([US-001](docs/plans/US-001-context.md), [US-002](docs/plans/US-002-context.md), [US-003](docs/plans/US-003-context.md), [US-004](docs/plans/US-004-context.md)) y plan ([US-001](docs/plans/US-001-plan.md), [US-002](docs/plans/US-002-plan.md), [US-003](docs/plans/US-003-plan.md), [US-004](docs/plans/US-004-plan.md)) |
| 1 y 6 | Escenarios ([US-001](bootstrap/src/test/resources/features/US-001-reservar-un-recurso.feature), [US-002](bootstrap/src/test/resources/features/US-002-compartir-las-reservas-en-una-base-de-datos.feature), [US-003](bootstrap/src/test/resources/features/US-003-ver-los-horarios-ocupados-de-un-dia.feature), [US-004](bootstrap/src/test/resources/features/US-004-reconocer-una-reserva-por-un-codigo-facil-de-recordar.feature)) |
| 3 a 5 | Diseño de los tests ([US-001](docs/plans/US-001-test-design.md), [US-002](docs/plans/US-002-test-design.md), [US-003](docs/plans/US-003-test-design.md), [US-004](docs/plans/US-004-test-design.md)) |
| 7 | Informe de calidad ([US-001](quality/reports/US-001-quality.json), [US-002](quality/reports/US-002-quality.json), [US-003](quality/reports/US-003-quality.json), [US-004](quality/reports/US-004-quality.json)) |
| 9 | Reporte final ([US-001](docs/reports/US-001-report.md), [US-002](docs/reports/US-002-report.md), [US-003](docs/reports/US-003-report.md), [US-004](docs/reports/US-004-report.md)) |

Las fases las siguió Claude, sin una persona que aprobara. Para probar el kit, escribí una historia nueva en `docs/user-stories/`. Compilá el kit, instalalo en esta carpeta y abrí Claude Code acá:

```bash
java -jar ../../target/kit.jar install --profile hexagonal-ddd-bc --modules por-bc
claude
```

Después, en Claude Code: `/implement-us US-005`.
