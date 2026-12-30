# Reporte de Implementación: US-001 - Reservar un recurso

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-001 |
| **Título** | Reservar un recurso |
| **Perfil** | hexagonal-ddd-bc |
| **Prioridad** | alta |
| **Puntos** | 5 |
| **Fecha del reporte** | 2026-12-30 |
| **Tiempo efectivo** | 7m 43s |

## Resumen ejecutivo

Un socio puede reservar un recurso para un día y un horario, y consultar la reserva por su número. El programa rechaza las superposiciones, los horarios que ya pasaron y los datos mal escritos, y dice por qué.

Terminó aprobada, sin excepciones de calidad. Las fases las siguió Claude: no hubo una persona que aprobara los escenarios, el plan ni la documentación, y el tracking lo registra así.

## Componentes implementados

- ✅ **T1 — Módulo reservas (módulo)**: `reservas/pom.xml`, `pom.xml`, `bootstrap/pom.xml` (cubre AC1, AC4)
- ✅ **T2 — Horario (value_object)**: `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` (cubre AC2, AC6)
- ✅ **T3 — Reserva (value_object)**: `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java` (cubre AC1, AC6)
- ✅ **T4 — Agenda (aggregate)**: `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java` (cubre AC1, AC2, AC3, AC6)
- ✅ **T5 — Agendas (port)**: `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` (cubre AC1, AC4)
- ✅ **T6 — CrearReserva (command)**: `reservas/src/main/java/club/reservas/application/command/CrearReserva.java` (cubre AC1)
- ✅ **T7 — CrearReservaHandler (command_handler)**: `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`, `reservas/src/main/java/club/reservas/application/PedidoRechazado.java` (cubre AC1, AC2, AC3)
- ✅ **T8 — VerReserva (query)**: `reservas/src/main/java/club/reservas/application/query/VerReserva.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaView.java` (cubre AC4)
- ✅ **T9 — VerReservaHandler (query_handler)**: `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java` (cubre AC4, AC5)
- ✅ **T10 — AgendasEnArchivo (repository)**: `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java` (cubre AC4)
- ✅ **T11 — ReservasApi (api)**: `reservas/src/main/java/club/reservas/api/ReservasApi.java` (cubre AC1, AC2, AC3, AC4, AC5, AC6)
- ✅ **T12 — Integración: Club (bootstrap)**: `bootstrap/src/main/java/club/bootstrap/Club.java` (cubre AC1, AC4)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | confirma la reserva y muestra su número | ✅ pasa |
| AC2 | rechaza una reserva que se superpone | ✅ pasa |
| AC2 | acepta una reserva que no se superpone | ✅ pasa |
| AC3 | rechaza una reserva que empieza en el pasado | ✅ pasa |
| AC4 | muestra una reserva hecha en otra ejecución | ✅ pasa |
| AC5 | informa que la reserva no existe | ✅ pasa |
| AC6 | rechaza un dato inválido y lo nombra | ✅ pasa |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 48 |
| Integración | 26 |
| Escenarios BDD | 7 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 5 | ≤ 10 |
| Cobertura (líneas y ramas) | 97.58% | ≥ 90.0% |

CodeGuard: 0 error(es) y 0 advertencia(s).

## Deuda técnica

- Dos ejecuciones simultáneas pueden pisarse: el archivo se lee y se escribe sin bloqueo.
- Cada operación lee el archivo completo.

## Próximos pasos

- Cancelar una reserva.
- Un segundo contexto, `socios`, para comprobar que quien reserva es socio. Probaría la comunicación entre contextos.

## Lecciones aprendidas

- Elegir la agenda como agregado dejó la regla de superposición en el dominio, con tests que no usan archivos.
- `CrearReservaHandler` convierte el error del dominio en uno de `application`, así la `api` no usa el dominio.
- La Fase 7 advirtió que dos errores perdían la causa original. Se corrigió antes de cerrar la fase, y cambió la firma de `PedidoRechazado` en el plan.
- La tabla de integración tiene 36 dependencias y la mayoría no necesita un test propio. Agruparlas la redujo a 15 filas.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 0s |
| 1 | Generación de Escenarios BDD | 0s |
| 2 | Generación del Plan | 0s |
| 3 | Implementación Guiada por Tareas | 4m 20s |
| 4 | Tests Unitarios | 46s |
| 5 | Tests de Integración | 50s |
| 6 | Validación BDD | 13s |
| 7 | Quality Gates | 50s |
| 8 | Documentación | 2s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-001-plan.md`, los resultados de Cucumber, `quality/reports/US-001-quality.json` y el tracking.*
