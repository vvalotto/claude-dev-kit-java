# Reservas del club

Reserva de recursos de un club, como una cancha, por línea de comandos. Es un proyecto Maven de varios módulos, con DDD y arquitectura hexagonal, y sin framework.

| Comando | Qué hace |
| --- | --- |
| `reservar recurso fecha desde hasta nombre` | Reserva si el horario está libre y muestra el número de la reserva |
| `ver número` | Muestra el recurso, la fecha, el horario y el nombre |

Termina con código 0 si salió bien y 1 si hubo un error. Las reservas se guardan en `reservas.txt`, en la carpeta donde se ejecuta.

## Uso

Hace falta Java 21 o posterior. Maven se descarga solo.

```bash
./mvnw package
java -cp "bootstrap/target/*:reservas/target/*" club.bootstrap.Club reservar cancha-1 2027-03-15 10:00 11:00 Ana
```

En Windows, los dos elementos de `-cp` se separan con `;`.

## Estructura

| Carpeta | Qué contiene |
| --- | --- |
| `reservas/…/domain/agenda` | Las reglas: `Agenda` reúne las reservas de un recurso en un día e impide que se superpongan |
| `reservas/…/application` | Los casos de uso: `CrearReservaHandler` y `VerReservaHandler` |
| `reservas/…/infrastructure` | `AgendasEnArchivo`, que guarda las reservas |
| `reservas/…/api` | `ReservasApi`, la entrada al contexto |
| `bootstrap` | `Club`, que conecta todo, y `ArquitecturaTest`, que controla las capas |

`ArquitecturaTest` corre con los demás tests. Para verlo actuar, usá `java.time.LocalDate.now()` en `Agenda` y ejecutá `./mvnw test`: la compilación termina con error y dice qué regla se violó.

## Cómo se hizo

Es el ejemplo del perfil `hexagonal-ddd-bc` de [claude-dev-kit-java](../../README.md). La historia [US-001](docs/user-stories/US-001.md) pasó por las diez fases de `/implement-us`:

| Fase | Artefacto |
| --- | --- |
| 0 y 2 | [Contexto](docs/plans/US-001-context.md) y [plan](docs/plans/US-001-plan.md) |
| 1 y 6 | [Escenarios](bootstrap/src/test/resources/features/US-001-reservar-un-recurso.feature) |
| 3 a 5 | [Diseño de los tests](docs/plans/US-001-test-design.md) |
| 7 | [Informe de calidad](quality/reports/US-001-quality.json) |
| 9 | [Reporte final](docs/reports/US-001-report.md) |

Las fases las siguió Claude, sin una persona que aprobara. Para probar el kit, escribí una historia nueva en `docs/user-stories/`. Compilá el kit, instalalo en esta carpeta y abrí Claude Code acá:

```bash
java -jar ../../target/kit.jar install --profile hexagonal-ddd-bc --modules por-bc
claude
```

Después, en Claude Code: `/implement-us US-002`.
