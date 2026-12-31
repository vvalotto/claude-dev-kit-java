# Reporte de Implementación: US-003 - Ver los horarios ocupados de un día

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-003 |
| **Título** | Ver los horarios ocupados de un día |
| **Perfil** | hexagonal-ddd-bc |
| **Prioridad** | alta |
| **Puntos** | 3 |
| **Fecha del reporte** | 2026-12-31 |
| **Tiempo efectivo** | 4m 7s |

## Resumen ejecutivo

Antes de reservar se puede ver qué horarios están ocupados, sin mostrar quién reservó. La `api` devuelve además los horarios y el número como datos, para la página web.

También se corrigió un error de la US-001: con el archivo, dos reservas a la vez podían superponerse o perderse. Terminó aprobada, sin excepciones de calidad. Las fases las siguió Claude, sin una persona que aprobara.

## Componentes implementados

- ✅ **T1 — VerAgenda (query)**: `reservas/src/main/java/club/reservas/application/query/VerAgenda.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaView.java` (cubre AC1)
- ✅ **T2 — VerAgendaHandler (query_handler)**: `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java` (cubre AC1, AC3)
- ✅ **T3 — AgendasEnArchivo (repository)**: `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java` (cubre AC4)
- ✅ **T4 — ReservasApi (api)**: `reservas/src/main/java/club/reservas/api/ReservasApi.java` (cubre AC1, AC2, AC3)
- ✅ **T5 — Integración: Club (bootstrap)**: `bootstrap/src/main/java/club/bootstrap/Club.java` (cubre AC1, AC2)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | muestra los horarios ocupados, en orden | ✅ pasa |
| AC2 | avisa que no hay reservas | ✅ pasa |
| AC3 | rechaza un dato inválido | ✅ pasa |
| AC4 | varias personas piden el mismo horario a la vez | ✅ pasa |
| AC4 | varias personas piden horarios distintos a la vez | ✅ pasa |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 52 |
| Integración | 44 |
| Escenarios BDD | 5 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 7 | ≤ 10 |
| Cobertura (líneas y ramas) | 97.98% | ≥ 90.0% |

CodeGuard: 0 error(es) y 0 advertencia(s).

## Deuda técnica

- El archivo se lee completo en cada consulta. Con muchas reservas conviene la base de datos.
- Queda un archivo `reservas.txt.candado`, vacío, junto a las reservas.

## Próximos pasos

- La página web, en [reservas-web](../../../reservas-web/README.md).
- Cancelar una reserva.

## Lecciones aprendidas

- La US-002 precisó el contrato de `Agendas.guardar`, pero solo se comprobó con la base. El repositorio en archivo no lo cumplía y ningún test lo mostraba.
- El dominio no cambió: la agenda ya sabía lo necesario.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 1s |
| 1 | Generación de Escenarios BDD | 1s |
| 2 | Generación del Plan | 1s |
| 3 | Implementación Guiada por Tareas | 2m 6s |
| 4 | Tests Unitarios | 9s |
| 5 | Tests de Integración | 38s |
| 6 | Validación BDD | 6s |
| 7 | Quality Gates | 18s |
| 8 | Documentación | 3s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-003-plan.md`, los resultados de Cucumber, `quality/reports/US-003-quality.json` y el tracking.*
