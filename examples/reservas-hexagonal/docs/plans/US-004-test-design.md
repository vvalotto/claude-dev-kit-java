# Diseño de tests: US-004

## T1 — Codigo

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| nombre | una palabra, varias, con tildes, espacios de más, con signos | "Victor", "María José Pérez", "Íñigo", " ana  paz ", "D'Angelo" | VICTOR, MARIA, INIGO, ANA, DANGELO | `elPrefijoEsLaPrimeraPalabraConLetras` |
| nombre | la primera palabra no tiene letras de la A a la Z | "3 Ana", "李雷 Li" | ANA, LI | ídem |
| nombre | sin ninguna letra de la A a la Z | "李雷", "123", "" | RESERVA | ídem |
| número | código de ese prefijo; límite de cifras | "ANA-1", "ANA-120", nueve y diez cifras | su orden; con diez cifras, 0 | `leeElOrdenSoloDeSusCodigos` |
| número | de otro prefijo, incompleto o largo | "ANABEL-3", "ANA-", "ANA-1x", "ANA", un número largo | 0 | ídem |
| prefijo y orden | normal | VICTOR, 2 | "VICTOR-2" | `seEscribeConElPrefijoYElOrden` |

## T2 — Agendas

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| número | en mayúsculas | "R-1" para "r-1" | la reserva | `encuentraSinDistinguirMayusculas`, en `AgendaTest` |
| agenda | cargada con una y sumada otra | 10, y se reserva 15 | nuevas: solo la de 15 | `distingueLasNuevasDeLasQueYaEstaban`, en `AgendaTest` |

`ultimoOrden` y `guardar` son de una interfaz: se prueban en T5.

## T3 — CrearReservaHandler

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| reservas con ese nombre | ninguna | Ana | ANA-1 | `guardaLaReservaYDevuelveSuNumero` |
| reservas con ese nombre | una, en otro recurso y otro día | Ana, Ana Paz | ANA-2; Eva sigue en EVA-1 | `sumaUnoPorCadaReservaConEseNombre` |
| pedido | rechazado antes de otro | superpuesto | el siguiente recibe ANA-2 | `unaReservaRechazadaNoGastaNumero` |
| código tomado por otro | límites: 1 y 99 veces | choca y después no | se confirma | `siOtroTomaElCodigoPruebaDeNuevo` |
| código tomado por otro | 100 veces | siempre choca | rechazo que pide volver a probar; no se guarda | `despuesDeCienIntentosAvisa` |

## T4 — Consultas

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| número | espacios y minúsculas | " ana-1 " | la reserva ANA-1 | `ignoraMayusculasYEspacios` |
| agenda | con reservas | 10 y 18 | cada horario con su número y nombre | `ordenaPorHoraDeInicio` |

## T5 — Repositorios

Se prueba en la Fase 5: usa archivos y la base de datos.

## T6 — ReservasApi

Se prueba en la Fase 5: traduce lo que hacen los handlers y el repositorio.

## Integración

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Codigo.java`, `reservas/src/main/java/club/reservas/domain/agenda/CodigoRepetido.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | el último orden entre todas las agendas; se encuentra sin distinguir mayúsculas; leer mientras otro guarda, en `AgendasEnArchivoIT` | código que ya tiene otra reserva: se rechaza y no se pierde ninguna; dos reservas iguales de personas distintas: la segunda se rechaza | — | AC2, AC4, AC5 |
| `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Codigo.java`, `reservas/src/main/java/club/reservas/domain/agenda/CodigoRepetido.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/BaseNoDisponible.java` | lo mismo, en `AgendasPostgresIT` | ídem | — | AC2, AC4, AC5 |
| `reservas/src/main/java/club/reservas/api/ReservasApi.java` → `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`, `reservas/src/main/java/club/reservas/application/command/CrearReserva.java`, `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerAgenda.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaView.java`, `reservas/src/main/java/club/reservas/application/query/VerReserva.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaView.java` | el código al reservar; código y nombre en la agenda, como texto y como datos, en `ReservasApiIT` | rechazos de la US-001 y la US-003, en `ReservasApiIT` | reloj | AC1, AC2, AC3 |
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/api/ReservasApi.java`, `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/BaseNoDisponible.java` | n/a — solo cambia cómo se crea un objeto; lo recorren `ClubIT` y los escenarios | n/a | — | — |
| `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java` → `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`, `reservas/src/main/java/club/reservas/application/command/CrearReserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Codigo.java`, `reservas/src/main/java/club/reservas/domain/agenda/CodigoRepetido.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — `CrearReservaHandlerTest` ya los usa reales; `Agendas` es una interfaz | n/a | — | — |
| `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java` → `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`, `reservas/src/main/java/club/reservas/application/query/VerAgenda.java`, `reservas/src/main/java/club/reservas/application/query/VerAgendaView.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — `VerAgendaHandlerTest` ya los usa reales | n/a | — | — |
| `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java` → `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`, `reservas/src/main/java/club/reservas/application/query/VerReserva.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaView.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java` | n/a — `VerReservaHandlerTest` ya los usa reales | n/a | — | — |
| `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java` → `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — `AgendaTest` ya los usa reales | n/a | — | — |
| `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Codigo.java`, `reservas/src/main/java/club/reservas/domain/agenda/CodigoRepetido.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — interfaz | n/a | — | — |
| `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java` → `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — `ReservaTest` ya los usa reales | n/a | — | — |
