# Reporte de Implementación: US-001 - Reservar desde el navegador

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-001 |
| **Título** | Reservar desde el navegador |
| **Perfil** | spring-webapp |
| **Prioridad** | alta |
| **Puntos** | 5 |
| **Fecha del reporte** | 2026-12-31 |
| **Tiempo efectivo** | 8m 50s |

## Resumen ejecutivo

Un socio puede ver los horarios de cada cancha, reservar y consultar una reserva desde el navegador, en la computadora o el teléfono. El sitio no repite ninguna regla: las toma del módulo de reservas, que no hubo que cambiar.

Terminó aprobada, sin excepciones de calidad. Las fases las siguió Claude, sin una persona que aprobara.

## Componentes implementados

- ✅ **T1 — Conexión con el negocio (config)**: `src/main/java/sitio/config/ReservasConfig.java`, `src/main/java/sitio/config/SeguridadConfig.java` (cubre AC2, AC4)
- ✅ **T2 — Oferta (settings)**: `src/main/java/sitio/reservas/web/Oferta.java`, `src/main/java/sitio/reservas/web/Franja.java` (cubre AC1, AC5)
- ✅ **T3 — ReservaForm (form)**: `src/main/java/sitio/reservas/web/ReservaForm.java` (cubre AC2, AC3)
- ✅ **T4 — Diseño común (layout)**: `src/main/resources/templates/layout.html`, `src/main/resources/static/css/estilos.css`, `src/main/resources/templates/error/404.html`, `src/main/resources/templates/error/4xx.html`, `src/main/resources/templates/error/5xx.html` (cubre AC7)
- ✅ **T5 — Páginas (template)**: `src/main/resources/templates/reservas/inicio.html`, `src/main/resources/templates/reservas/nueva.html`, `src/main/resources/templates/reservas/reserva.html`, `src/main/resources/templates/reservas/consulta.html` (cubre AC1, AC2, AC3, AC4, AC5, AC6, AC7)
- ✅ **T6 — ReservasController (controller)**: `src/main/java/sitio/reservas/web/ReservasController.java` (cubre AC1, AC2, AC3, AC4, AC5)
- ✅ **T7 — Configuración (application)**: `src/main/java/sitio/SitioApplication.java`, `src/main/resources/application.properties` (cubre AC1, AC5)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | muestra la primera cancha y el día de hoy | ✅ pasa |
| AC1 | muestra las horas ocupadas de otra cancha y otro día | ✅ pasa |
| AC2 | reserva una hora libre | ✅ pasa |
| AC3 | muestra el motivo del rechazo y conserva lo escrito | ✅ pasa |
| AC4 | consulta una reserva por su número | ✅ pasa |
| AC4 | informa que el número no existe | ✅ pasa |
| AC5 | rechaza un dato inválido | ✅ pasa |
| AC6 | muestra el HTML como texto | ✅ pasa |
| AC7 | — | verificación manual, confirmada en la Fase 6 |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 28 |
| Integración | 23 |
| Escenarios BDD | 8 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 6 | ≤ 10 |
| Cobertura (líneas y ramas) | 98.43% | ≥ 90.0% |

CodeGuard: 0 error(es) y 0 advertencia(s).

## Deuda técnica

- Las horas de apertura solo ordenan lo que se muestra: quien cambia la hora en el formulario puede reservar a las 3 de la mañana. Es una regla del negocio y le falta al módulo de reservas.
- La lista de canchas la controla el sitio; la terminal todavía acepta cualquier nombre.
- Quien conoce el número de una reserva ve el nombre de quien reservó.
- Las fechas de los textos se ven como «2027-03-15», igual que en la terminal.

## Próximos pasos

- Llevar las canchas y el horario de apertura al módulo de reservas, para que valgan también en la terminal.
- Cancelar una reserva.
- Pedir usuario, antes de abrir el sitio a otras computadoras.

## Lecciones aprendidas

- La búsqueda por número redirigía a `/reservas/{número}`. Con un «%» o una «/», Spring Security rechazaba la dirección y la persona no veía qué había buscado. Lo encontró un test de integración: lo que se escribe viaja ahora como parámetro.
- HtmlUnit 5.6.0 lee «12:00» como «00:00» en un campo de hora. En Chromium el mismo formulario funciona. Los escenarios usan otras horas.
- Al mostrar el nombre sin protección (`th:utext`), el escenario del criterio 6 falla, como se esperaba.
- La Fase 3 no quedó medida, y la Fase 2 figura abierta: un error al dar los comandos de tracking, que se vio recién en este reporte.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 0s |
| 1 | Generación de Escenarios BDD | 0s |
| 2 | Generación del Plan de Implementación | en curso |
| 4 | Tests Unitarios | 1m 8s |
| 5 | Tests de Integración | 1m 7s |
| 6 | Validación BDD | 2m 3s |
| 7 | Quality Gates | 1m 10s |
| 8 | Documentación | 3s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-001-plan.md`, los resultados de Cucumber, `quality/reports/US-001-quality.json` y el tracking.*
