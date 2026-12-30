# Plan de Implementación: US-002 - Compartir las reservas en una base de datos

## Información de la Historia

**US:** US-002
**Título:** Compartir las reservas en una base de datos
**Prioridad:** alta
**Puntos:** 5
**Perfil:** hexagonal-ddd-bc
**Patrón:** hexagonal

## Resumen

**Como** administrador del club
**Quiero** que las reservas estén en una base de datos
**Para** que se pueda reservar desde varias computadoras a la vez

## Diseño

- **El dominio no cambia.** `Agenda` sigue cuidando que las reservas no se superpongan.
- **La base repite esa regla** con una restricción de exclusión de PostgreSQL. Dos programas pueden leer la misma agenda vacía a la vez, y ninguno ve la reserva del otro. La restricción rechaza a la segunda, y el repositorio traduce ese error a `ReservaRechazada`.
- **`guardar` solo agrega.** Si reemplazara la agenda completa, borraría lo que otro programa guardó después de la lectura.

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | Guarda en la base si está configurada | T1, T2, T3 |
| AC2 | Confirma una sola de las reservas simultáneas | T1, T2 |
| AC3 | Informa que la base no responde | T2, T3 |

## Tareas

- [x] T1 — Agendas (port)
  - `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`: precisa qué pasa al guardar si otro reservó antes
  - Contrato:
    - `void Agendas.guardar(Agenda agenda)` — agrega las reservas nuevas y no toca las guardadas; lanza `ReservaRechazada` si otro programa guardó antes una que se superpone
  - Cubre: AC1, AC2
- [x] T2 — AgendasPostgres (repository)
  - `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java`: una fila por reserva
  - `reservas/src/main/java/club/reservas/infrastructure/persistence/BaseNoDisponible.java`: error que se le puede mostrar al usuario
  - `reservas/pom.xml`: driver de PostgreSQL y el PostgreSQL de los tests
  - `pom.xml`: versión del PostgreSQL de los tests
  - Contrato:
    - `AgendasPostgres(String url)` — dirección JDBC; no se conecta hasta la primera operación, que crea la tabla si falta
    - `Agenda AgendasPostgres.de(String recurso, LocalDate fecha)` — lanza `BaseNoDisponible` si la base falla
    - `Optional<Agenda> AgendasPostgres.conReserva(String numero)` — ídem
    - `void AgendasPostgres.guardar(Agenda agenda)` — ídem; todas las reservas nuevas o ninguna
    - `BaseNoDisponible(Throwable causa)` — el mensaje no incluye la dirección
  - Cubre: AC1, AC2, AC3
- [x] T3 — Integración: Club (bootstrap)
  - `bootstrap/src/main/java/club/bootstrap/Club.java`: elige el repositorio según `CLUB_DB` e informa si la base no responde
  - `bootstrap/pom.xml`: el PostgreSQL de los tests, para los escenarios
  - Contrato: ninguno — conecta los objetos
  - Cubre: AC1, AC3

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `Agendas` (`reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`) | sí | modificar |
| `AgendasEnArchivo` (`reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java`) | sí | reutilizar, sin cambios |
| `Club` (`bootstrap/src/main/java/club/bootstrap/Club.java`) | sí | modificar |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** `org.postgresql:postgresql` 42.7.15; para los tests, `io.zonky.test:embedded-postgres` 2.2.3 con PostgreSQL 18.7
