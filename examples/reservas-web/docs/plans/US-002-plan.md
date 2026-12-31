# Plan de Implementación: US-002 - Ver en la lista quién reservó y con qué código

## Información de la Historia

**US:** US-002
**Título:** Ver en la lista quién reservó y con qué código
**Prioridad:** alta
**Puntos:** 2
**Perfil:** spring-webapp
**Patrón:** layered

## Resumen

**Como** socio del club
**Quiero** ver en la lista de horarios el código y el nombre de cada reserva
**Para** encontrar la mía sin haber anotado el número

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | Código y nombre en cada hora ocupada | T1, T3 |
| AC2 | Una reserva en varias horas y varias en una hora | T1, T3 |
| AC3 | El código lleva a la reserva | T3 |
| AC4 | Las horas pasadas también muestran su reserva | T1, T3 |
| AC5 | El HTML se ve como texto y un nombre largo no rompe la página | T2, T3 |

## Tareas

- [x] T1 — Reservas de cada franja (settings)
  - `src/main/java/sitio/reservas/web/Franja.java`: suma las reservas que ocupan esa hora
  - `src/main/java/sitio/reservas/web/Oferta.java`: le da a cada franja los turnos que comparten algún momento con ella, también si ya pasó
  - Contrato:
    - `Franja(LocalTime desde, LocalTime hasta, Franja.Estado estado, List<ReservasApi.Turno> reservas)` — guarda una copia de la lista, que no se puede modificar
    - `List<Franja> Oferta.franjas(LocalDate dia, List<ReservasApi.Turno> ocupados, LocalDateTime ahora)` — misma firma; cada franja trae todos los turnos que la tocan, en el orden recibido, o una lista vacía; el estado se decide igual que antes
  - Cubre: AC1, AC2, AC4
- [x] T2 — Estilos de las reservas (layout)
  - `src/main/resources/static/css/estilos.css`: las reservas dentro de cada hora; un nombre largo baja de renglón, también si no tiene espacios
  - Contrato: ninguno — solo presentación
  - Cubre: AC5
- [x] T3 — Lista de horarios (template)
  - `src/main/resources/templates/reservas/inicio.html`: en cada hora, una lista con el código, que es un enlace a `/reservas/{numero}`, y el nombre como texto
  - Contrato: ninguno — solo presentación
  - Cubre: AC1, AC2, AC3, AC4, AC5

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `ReservasApi.Turno` (`club.reservas.api`, del módulo `ar.edu.ejemplo:reservas`) | sí, con `numero` y `nombre` | reutilizar, sin cambios |
| `Franja` (`src/main/java/sitio/reservas/web/Franja.java`) | sí | modificar |
| `Oferta` (`src/main/java/sitio/reservas/web/Oferta.java`) | sí | modificar |
| `ReservasController` (`src/main/java/sitio/reservas/web/ReservasController.java`) | sí | reutilizar, sin cambios: ya pasa los turnos a `Oferta` y ya muestra una reserva por su número |
| Lista de horarios (`src/main/resources/templates/reservas/inicio.html`) | sí | modificar |
| Estilos (`src/main/resources/static/css/estilos.css`) | sí | modificar |

**Historias bloqueantes:** US-004 de `../reservas-hexagonal`, ya terminada e instalada: códigos cortos y nombre en la agenda
**Librerías nuevas:** ninguna

## Tests de la US-001 que cambian

- `unaHoraOcupadaNoSeOfreceNiDiceQuienReservo`, en `ReservasControllerIT`: comprueba lo contrario de esta historia.
- Los de `OfertaTest` que arman una `Franja`: el constructor recibe un dato más.
- El paso «a las … se ve …» de `SitioSteps`: espera que el estado sea lo último de la fila. Tiene que leer solo el estado.
