# Reporte de Implementación: US-004 - Reconocer una reserva por un código fácil de recordar

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-004 |
| **Título** | Reconocer una reserva por un código fácil de recordar |
| **Perfil** | hexagonal-ddd-bc |
| **Prioridad** | alta |
| **Puntos** | 3 |
| **Fecha del reporte** | 2026-12-31 |
| **Tiempo efectivo** | 7m 11s |

## Resumen ejecutivo

Cada reserva tiene ahora un código con el primer nombre y un contador, como `VICTOR-1`, y la agenda lo muestra junto al nombre. Los números largos de antes siguen sirviendo.

También se corrigió un error de la US-003: con el archivo, consultar mientras otra persona guardaba podía mostrar que no había reservas. Terminó aprobada, sin excepciones de calidad. Las fases las siguió Claude, sin una persona que aprobara.

## Componentes implementados

- ✅ **T1 — Codigo (value_object)**: `reservas/src/main/java/club/reservas/domain/agenda/Codigo.java` (cubre AC1)
- ✅ **T2 — Agendas (port)**: `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/CodigoRepetido.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java` (cubre AC2, AC4, AC5)
- ✅ **T3 — CrearReservaHandler (command_handler)**: `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java` (cubre AC1, AC4)
- ✅ **T4 — Consultas (query_handler)**: `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaView.java` (cubre AC2, AC3)
- ✅ **T5 — Repositorios (repository)**: `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java` (cubre AC2, AC4, AC5)
- ✅ **T6 — ReservasApi (api)**: `reservas/src/main/java/club/reservas/api/ReservasApi.java` (cubre AC3)
- ✅ **T7 — Integración: Club (bootstrap)**: `bootstrap/src/main/java/club/bootstrap/Club.java` (cubre AC1)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | el código lleva el primer nombre | ✅ pasa |
| AC1 | la reserva siguiente suma uno, en cualquier recurso y día | ✅ pasa |
| AC1 | una reserva rechazada no gasta número | ✅ pasa |
| AC2 | encuentra la reserva aunque se escriba distinto | ✅ pasa |
| AC3 | la agenda muestra el código y el nombre | ✅ pasa |
| AC4 | con el archivo, dos personas con el mismo nombre no comparten código | ✅ pasa |
| AC4 | con la base de datos, dos personas con el mismo nombre no comparten código | ✅ pasa |
| AC5 | encuentra una reserva con el número largo de antes | ✅ pasa |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 80 |
| Integración | 55 |
| Escenarios BDD | 8 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 7 | ≤ 10 |
| Cobertura (líneas y ramas) | 98.43% | ≥ 90.0% |

CodeGuard: 0 error(es) y 2 advertencia(s).

## Deuda técnica

- El código se puede adivinar: con `ver`, cualquiera puede consultar la reserva de otro. Los datos son los mismos que ya muestra la agenda.
- `AgendasPostgres` lee todos los códigos con el mismo prefijo para saber el último. Con miles de reservas por nombre conviene calcularlo en la base.
- Si más adelante se cancelan reservas, el último código de un nombre se podría volver a usar.

## Próximos pasos

- La página web muestra el código y el nombre: [US-002 de reservas-web](../../../reservas-web/docs/user-stories/US-002.md).
- Limitar las reservas al horario de apertura del club.

## Lecciones aprendidas

- El número al azar escondía una debilidad: los repositorios reconocían una reserva ya guardada porque era igual a otra. Con el código corto, dos personas con el mismo nombre que pedían el mismo horario tenían reservas iguales, y a las dos se les confirmaba. Lo mostró el escenario de reservas simultáneas de la US-003. Ahora la agenda dice cuáles son nuevas.
- El error al consultar durante un guardado apareció en la integración continua, una vez. El test que lo reproduce lee sin parar mientras otro guarda, y falla siempre con el código anterior.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 0s |
| 1 | Generación de Escenarios BDD | 1s |
| 2 | Generación del Plan de Implementación | 1s |
| 3 | Implementación Guiada por Tareas | 3m 26s |
| 4 | Tests Unitarios | 50s |
| 5 | Tests de Integración | 1m 40s |
| 6 | Validación BDD | 10s |
| 7 | Quality Gates | 46s |
| 8 | Documentación | 5s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-004-plan.md`, los resultados de Cucumber, `quality/reports/US-004-quality.json` y el tracking.*
