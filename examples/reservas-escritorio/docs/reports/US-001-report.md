# Reporte de Implementación: US-001 - Reservar desde el mostrador

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-001 |
| **Título** | Reservar desde el mostrador |
| **Perfil** | javafx-mvc |
| **Prioridad** | alta |
| **Puntos** | 5 |
| **Fecha del reporte** | 2026-12-31 |
| **Tiempo efectivo** | 2m 51s |

## Resumen ejecutivo

Quien atiende el mostrador puede ver los horarios de cada cancha y reservar desde una ventana, con el mouse o solo con el teclado. La ventana no repite ninguna regla: las toma del módulo de reservas, que no hubo que cambiar.

Terminó aprobada, sin excepciones de calidad. La hizo Claude, sin una persona que aprobara, junto con el perfil `javafx-mvc`: el código se escribió antes de recorrer las fases, así que los tiempos solo miden las verificaciones.

## Componentes implementados

- ✅ **T1 — Trabajo en segundo plano (tasks)**: `src/main/java/mostrador/ui/tasks/Tasks.java` (cubre AC5, AC6)
- ✅ **T2 — Avisos entre paneles (events)**: `src/main/java/mostrador/ui/events/ClubEvents.java`, `src/main/java/mostrador/ui/events/Turno.java` (cubre AC2, AC3)
- ✅ **T3 — Oferta (view_model)**: `src/main/java/mostrador/ui/agenda/Oferta.java`, `src/main/java/mostrador/ui/agenda/Franja.java` (cubre AC1)
- ✅ **T4 — Día escrito (view_model)**: `src/main/java/mostrador/ui/agenda/FechaCorta.java` (cubre AC1, AC7)
- ✅ **T5 — Panel de horarios (model, controller, view)**: `src/main/java/mostrador/ui/agenda/AgendaModel.java`, `src/main/java/mostrador/ui/agenda/AgendaController.java`, `src/main/java/mostrador/ui/agenda/AgendaView.java` (cubre AC1, AC2, AC3, AC4, AC6, AC7)
- ✅ **T6 — Panel para reservar (model, controller, view)**: `src/main/java/mostrador/ui/alta/AltaModel.java`, `src/main/java/mostrador/ui/alta/AltaController.java`, `src/main/java/mostrador/ui/alta/AltaView.java` (cubre AC2, AC3, AC4, AC5, AC6, AC7)
- ✅ **T7 — Aplicación (window, settings, application)**: `src/main/java/mostrador/app/Ventana.java`, `src/main/java/mostrador/app/Ajustes.java`, `src/main/java/mostrador/app/MostradorApp.java`, `src/main/java/mostrador/app/Main.java`, `src/main/resources/mostrador/app/club.properties`, `src/main/resources/mostrador/app/mostrador.css` (cubre AC1, AC2)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | muestra los horarios de hoy de la primera cancha | ✅ pasa |
| AC1 | muestra otra cancha y otro día | ✅ pasa |
| AC2 | reserva y el horario pasa a ocupado | ✅ pasa |
| AC3 | muestra el motivo del rechazo y cómo quedaron los horarios | ✅ pasa |
| AC4 | solo se elige un horario libre y se confirma con uno elegido | ✅ pasa |
| AC5 | mientras se guarda, la ventana responde y no se confirma otra vez | ✅ pasa |
| AC6 | avisa que no se pueden leer las reservas y permite reintentar | ✅ pasa |
| AC6 | avisa que no se pudo guardar y permite reintentar | ✅ pasa |
| AC7 | — | verificación manual, confirmada en la Fase 6 |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 44 |
| Integración | 6 |
| Escenarios BDD | 8 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 5 | ≤ 10 |
| Cobertura (líneas y ramas) | 98.35% | ≥ 90.0% |

CodeGuard: 0 error(es) y 0 advertencia(s).

## Deuda técnica

- Las horas de apertura solo ordenan lo que se muestra. Es una regla del negocio y le falta al módulo de reservas.
- La lista de canchas la controla la ventana; la terminal todavía acepta cualquier nombre.
- El motivo de un rechazo muestra el día como «2027-03-15», igual que en la terminal, y no como «15/03/2027».
- Si otra persona reserva desde otro programa, la lista no cambia sola: hay que tocar Actualizar. Reservar un horario ocupado se rechaza igual.
- La ventana se vio en Linux. En macOS y Windows falta mirarla.

## Próximos pasos

- Llevar las canchas y el horario de apertura al módulo de reservas.
- Buscar una reserva por su código, como en el sitio.
- Armar un instalador, para usarla sin Maven.

## Lecciones aprendidas

- La lista volvía a crear sus botones cada vez que cambiaba. Con el teclado, elegir un horario hacía perder el foco. Se vio al escribir el test que no usa el mouse, y ahora los botones se reutilizan.
- Mientras se actualizaban los horarios, la lista se vaciaba y volvía a llenarse. Ahora los anteriores siguen a la vista, y lo que se elige mientras tanto no se pierde.
- Correr a mano lo que va en segundo plano permitió probar «mientras se guarda» sin esperas ni resultados al azar.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 4 | Tests Unitarios | 14s |
| 5 | Tests de Integración | 50s |
| 6 | Validación BDD | 23s |
| 7 | Quality Gates | 1m 15s |
| 8 | Documentación | 3s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-001-plan.md`, los resultados de Cucumber, `quality/reports/US-001-quality.json` y el tracking.*
