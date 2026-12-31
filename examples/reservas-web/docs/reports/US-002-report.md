# Reporte de Implementación: US-002 - Ver en la lista quién reservó y con qué código

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-002 |
| **Título** | Ver en la lista quién reservó y con qué código |
| **Perfil** | spring-webapp |
| **Prioridad** | alta |
| **Puntos** | 2 |
| **Fecha del reporte** | 2026-12-31 |
| **Tiempo efectivo** | 26m 48s |

## Resumen ejecutivo

La lista de horarios muestra, en cada hora ocupada, el código y el nombre de quien reservó. El código es un enlace a la reserva, así que un socio encuentra la suya sin haber anotado el número. También se ven las reservas de las horas que ya pasaron y todas las que comparten una misma hora.

Los cinco criterios se cumplen, sin fases reabiertas ni excepciones de calidad. La parte del AC5 sobre un nombre largo en un teléfono no tiene escenario: el usuario la verificó a mano y la aprobó en la Fase 6.

## Componentes implementados

- ✅ **T1 — Reservas de cada franja (settings)**: `src/main/java/sitio/reservas/web/Franja.java`, `src/main/java/sitio/reservas/web/Oferta.java` (cubre AC1, AC2, AC4)
- ✅ **T2 — Estilos de las reservas (layout)**: `src/main/resources/static/css/estilos.css` (cubre AC5)
- ✅ **T3 — Lista de horarios (template)**: `src/main/resources/templates/reservas/inicio.html` (cubre AC1, AC2, AC3, AC4, AC5)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | cada hora ocupada muestra el código y el nombre | ✅ pasa |
| AC2 | una reserva de varias horas aparece en cada una | ✅ pasa |
| AC2 | una hora con dos reservas muestra las dos | ✅ pasa |
| AC3 | el código lleva a la página de esa reserva | ✅ pasa |
| AC4 | una hora que ya pasó también muestra su reserva | ✅ pasa |
| AC5 | muestra como texto un nombre que contiene HTML | ✅ pasa |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 38 |
| Integración | 26 |
| Escenarios BDD | 6 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 6 | ≤ 10 |
| Cobertura (líneas y ramas) | 100.0% | ≥ 90.0% |

CodeGuard: 0 error(es) y 0 advertencia(s).

## Deuda técnica

- Un nombre largo sin espacios genera un código igual de largo, porque el módulo de reservas usa la primera palabra completa. La página lo muestra bien, en varios renglones, pero cuesta recordarlo o escribirlo. Se resolvería en `../reservas-hexagonal`.

## Próximos pasos

- Pedir usuario antes de abrir el sitio a otras computadoras: ahora la lista muestra los nombres a cualquiera que entre.

## Lecciones aprendidas

- Reservar desde las 09:30, la hora fija de los tests, permitió probar una hora pasada con reserva sin cambiar el reloj ni escribir el archivo a mano.
- Cargar reservas de muestra y mirar la página a 375 píxeles mostró que el código también puede ser largo, algo que los escenarios no decían.
- Los pasos de los escenarios se escribieron en la Fase 5 y no en la 6: `kit test all` ya corre los escenarios, y sin pasos fallan. Convendría que el kit aclare ese orden.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 3s |
| 1 | Generación de Escenarios BDD | 40s |
| 2 | Generación del Plan de Implementación | 4m 24s |
| 3 | Implementación Guiada por Tareas | 4m 14s |
| 4 | Tests Unitarios | 46s |
| 5 | Tests de Integración | 4m 3s |
| 6 | Validación BDD | 3m 37s |
| 7 | Quality Gates | 2m 30s |
| 8 | Documentación | 4m 24s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-002-plan.md`, los resultados de Cucumber, `quality/reports/US-002-quality.json` y el tracking.*
