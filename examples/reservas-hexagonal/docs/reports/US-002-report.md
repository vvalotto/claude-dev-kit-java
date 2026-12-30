# Reporte de Implementación: US-002 - Compartir las reservas en una base de datos

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-002 |
| **Título** | Compartir las reservas en una base de datos |
| **Perfil** | hexagonal-ddd-bc |
| **Prioridad** | alta |
| **Puntos** | 5 |
| **Fecha del reporte** | 2026-12-30 |
| **Tiempo efectivo** | 4m 18s |

## Resumen ejecutivo

Varias computadoras pueden usar las mismas reservas, guardadas en PostgreSQL. Si varias personas piden el mismo horario a la vez, se confirma una sola. Sin la variable `CLUB_DB`, el programa sigue usando el archivo.

Terminó aprobada, sin excepciones de calidad. Las fases las siguió Claude, sin una persona que aprobara.

## Componentes implementados

- ✅ **T1 — Agendas (port)**: `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` (cubre AC1, AC2)
- ✅ **T2 — AgendasPostgres (repository)**: `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/BaseNoDisponible.java`, `reservas/pom.xml`, `pom.xml` (cubre AC1, AC2, AC3)
- ✅ **T3 — Integración: Club (bootstrap)**: `bootstrap/src/main/java/club/bootstrap/Club.java`, `bootstrap/pom.xml` (cubre AC1, AC3)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | una computadora ve lo que reservó otra | ✅ pasa |
| AC1 | sin base de datos configurada se usa el archivo | ✅ pasa |
| AC2 | varias personas piden el mismo horario a la vez | ✅ pasa |
| AC3 | la base de datos no responde | ✅ pasa |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 48 |
| Integración | 38 |
| Escenarios BDD | 4 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 5 | ≤ 10 |
| Cobertura (líneas y ramas) | 95.37% | ≥ 90.0% |

CodeGuard: 0 error(es) y 1 advertencia(s).

## Deuda técnica

- Si la base rechaza una reserva simultánea, el error dice que se superpone pero no con qué horario.
- `ReservaRechazada` no guarda el error de la base como causa. CodeGuard lo advierte.
- Cada operación comprueba si la tabla existe. Con mucho uso convendría crearla aparte.

## Próximos pasos

- Pasar a la base las reservas que ya están en el archivo.
- Cancelar una reserva.

## Lecciones aprendidas

- El dominio, los casos de uso y la `api` no cambiaron: alcanzó con otro repositorio.
- El test con una base real probó la restricción que evita reservas simultáneas. Un doble en memoria no puede hacerlo.
- La primera definición de `guardar` reemplazaba la agenda completa, y con dos programas a la vez habría borrado reservas ajenas. Se cambió en el plan.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 0s |
| 1 | Generación de Escenarios BDD | 0s |
| 2 | Generación del Plan | 0s |
| 3 | Implementación Guiada por Tareas | 26s |
| 4 | Tests Unitarios | 7s |
| 5 | Tests de Integración | 40s |
| 6 | Validación BDD | 43s |
| 7 | Quality Gates | 42s |
| 8 | Documentación | 2s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-002-plan.md`, los resultados de Cucumber, `quality/reports/US-002-quality.json` y el tracking.*
