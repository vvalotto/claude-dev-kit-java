# Diseño de tests: US-003

## T2 — VerAgendaHandler

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| agenda | sin reservas | ninguna | lista vacía | `unDiaSinReservasDaUnaListaVacia` |
| agenda | reservas cargadas en otro orden | 18:00 y después 10:00 | 10:00, 18:00 | `ordenaPorHoraDeInicio` |
| agenda | reservas de otro recurso y de otro día | cancha-2; 16 de marzo | no figuran | `soloMuestraElRecursoYElDiaPedidos` |
| recurso | vacío | " " | `PedidoRechazado` que nombra el recurso | `rechazaUnRecursoVacio` |

## T3 — AgendasEnArchivo

Se prueba en la Fase 5: usa archivos.

## T4 — ReservasApi

Se prueba en la Fase 5: traduce lo que hacen los handlers y el repositorio.

## Integración

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/api/ReservasApi.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java` | `agenda` muestra los horarios, en `ClubIT` | comando incompleto: la ayuda, en `ClubIT` (US-001) | reloj, salida y errores | AC1 |
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/BaseNoDisponible.java` | n/a — sin cambios en esta US; los recorre `ClubIT` | n/a | — | — |
| `reservas/src/main/java/club/reservas/api/ReservasApi.java` → `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerAgenda.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaView.java`, `reservas/src/main/java/club/reservas/application/PedidoRechazado.java` | los horarios como texto y como datos; un día sin reservas, en `ReservasApiIT` | recurso vacío y fecha mal escrita, en `ReservasApiIT` | reloj, números | AC1, AC2, AC3 |
| `reservas/src/main/java/club/reservas/api/ReservasApi.java` → `reservas/src/main/java/club/reservas/application/command/CrearReserva.java`, `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerReserva.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaView.java` | n/a — sin cambios en esta US; los recorre `ReservasApiIT` (US-001) | n/a | — | — |
| `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java` → `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`, `reservas/src/main/java/club/reservas/application/query/VerAgenda.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaView.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — `VerAgendaHandlerTest` ya los usa reales; `Agendas` es una interfaz | n/a | — | — |
| `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | conserva lo que otro guardó después de la lectura, en `AgendasEnArchivoIT` | se superpone con lo que otro guardó: se rechaza y no se guarda | — | AC4 |
