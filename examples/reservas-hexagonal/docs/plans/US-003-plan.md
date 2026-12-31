# Plan de Implementación: US-003 - Ver los horarios ocupados de un día

## Información de la Historia

**US:** US-003
**Título:** Ver los horarios ocupados de un día
**Prioridad:** alta
**Puntos:** 3
**Perfil:** hexagonal-ddd-bc
**Patrón:** hexagonal

## Resumen

**Como** socio de un club
**Quiero** ver qué horarios ya están ocupados
**Para** elegir uno libre antes de reservar

## Diseño

- **El dominio no cambia.** `Agendas.de` ya da la agenda de un día.
- **El archivo pasa a cumplir el contrato de `Agendas.guardar`.** Con un candado, de a uno por vez: vuelve a leer, comprueba que las reservas nuevas no se superpongan con lo guardado y las agrega. El candado vale también entre programas.

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | Muestra los horarios ocupados, en orden | T1, T2, T4, T5 |
| AC2 | Avisa que no hay reservas | T4, T5 |
| AC3 | Rechaza un dato inválido | T2, T4 |
| AC4 | Reservas simultáneas con el archivo | T3 |

## Tareas

- [x] T1 — VerAgenda (query)
  - `reservas/src/main/java/club/reservas/application/query/VerAgenda.java`: qué recurso y qué día
  - `reservas/src/main/java/club/reservas/application/query/VerAgendaView.java`: los horarios ocupados
  - Contrato:
    - `VerAgenda(String recurso, LocalDate fecha)`
    - `VerAgendaView(List<Turno> ocupados)`, con `Turno(LocalTime desde, LocalTime hasta)`
  - Cubre: AC1
- [x] T2 — VerAgendaHandler (query_handler)
  - `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java`: busca los horarios ocupados
  - Contrato:
    - `VerAgendaHandler(Agendas agendas)`
    - `VerAgendaView VerAgendaHandler.ejecutar(VerAgenda consulta)` — ordenados por hora de inicio; lanza `PedidoRechazado` si falta el recurso
  - Cubre: AC1, AC3
- [x] T3 — AgendasEnArchivo (repository)
  - `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java`: guarda de a uno por vez
  - Contrato:
    - `void AgendasEnArchivo.guardar(Agenda agenda)` — agrega las reservas nuevas y no toca las guardadas; lanza `ReservaRechazada` si otro guardó antes una que se superpone
  - Cubre: AC4
- [x] T4 — ReservasApi (api)
  - `reservas/src/main/java/club/reservas/api/ReservasApi.java`: agrega la consulta del día y el número de la reserva como dato
  - Contrato:
    - `Alta ReservasApi.reservar(String recurso, String fecha, String desde, String hasta, String nombre)` — `Alta(Respuesta respuesta, String numero)`; antes devolvía solo la `Respuesta`
    - `ReservasApi(CrearReservaHandler crear, VerReservaHandler ver, VerAgendaHandler verAgenda)`
    - `Dia ReservasApi.agenda(String recurso, String fecha)` — `Dia(Respuesta respuesta, List<Turno> ocupados)`, con `Turno(LocalTime desde, LocalTime hasta)`; si se rechaza, `ocupados` está vacía
  - Cubre: AC1, AC2, AC3
- [x] T5 — Integración: Club (bootstrap)
  - `bootstrap/src/main/java/club/bootstrap/Club.java`: conecta la consulta y atiende el comando `agenda`
  - Contrato: ninguno — conecta los objetos
  - Cubre: AC1, AC2

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `Agendas` (`reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`) | sí | reutilizar, sin cambios |
| `AgendasEnArchivo` (`reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java`) | sí | modificar |
| `ReservasApi` (`reservas/src/main/java/club/reservas/api/ReservasApi.java`) | sí | modificar |
| `Club` (`bootstrap/src/main/java/club/bootstrap/Club.java`) | sí | modificar |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** ninguna
