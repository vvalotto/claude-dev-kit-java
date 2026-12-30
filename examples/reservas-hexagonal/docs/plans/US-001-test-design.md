# Diseño de tests — US-001

## T2 — Horario

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `Horario(desde, hasta)` | termina después; termina antes (inválida) | hasta = desde (inválida); hasta = desde + 1 minuto | — |
| `seSuperponeCon(otro)` | anterior; posterior; se cruza al principio; se cruza al final; adentro; lo contiene; idéntico | termina justo cuando el otro empieza y al revés (no); un minuto en común (sí) | — |
| `toString()` | con horas de un dígito | n/a — sin orden | — |

## T3 — Reserva

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `Reserva(numero, horario, nombre)` | nombre con texto; vacío; solo espacios (inválidas) | n/a — el largo no tiene tope | — |

## T4 — Agenda

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `Agenda(recurso, fecha, reservas)` | recurso con texto; vacío; solo espacios; copia la lista: cambiar la original no la afecta | n/a — el largo no tiene tope | — |
| `reservar(reserva, ahora)` | agenda vacía; horario libre; superpuesto con la primera; con la segunda; fecha pasada; al rechazar, la agenda no cambia | empieza un minuto antes de ahora (inválida), justo ahora, un minuto después | — |
| `reserva(numero)` | está; no está | 0 reservas | — |
| `reservas()` | en el orden en que se hicieron; la lista devuelta no se puede cambiar | n/a — sin orden | — |
| `recurso()`, `fecha()` | trivial — getters | trivial | — |

### Caja blanca (T2 a T4)

Sin casos nuevos: los de caja negra ejercen todas las ramas.

## T5 — Agendas

trivial — interfaz.

## T6 — CrearReserva

trivial — `record` sin validaciones.

## T7 — CrearReservaHandler

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `ejecutar(comando)` | aceptada: guarda en la agenda del recurso y la fecha pedidos y devuelve el número generado; rechazada por la agenda (superpuesta, pasada) o por un dato (horario, nombre, recurso): lanza `PedidoRechazado` con el motivo del dominio y no guarda | n/a — los límites son del dominio (T2 a T4) | `Agendas` en memoria, número y reloj fijos |

## T8 — VerReserva

trivial — `record` sin validaciones.

## T9 — VerReservaHandler

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `ejecutar(consulta)` | existe: devuelve sus datos y no los de otra reserva de la agenda; no existe: lanza `PedidoRechazado` y nombra el número | n/a — sin orden | `Agendas` en memoria |

### Caja blanca (T7 y T9)

Sin casos nuevos: los de caja negra ejercen todas las ramas.

## T10 — AgendasEnArchivo

Se prueba en la Fase 5: lee y escribe un archivo.

## T11 — ReservasApi

Se prueba en la Fase 5: es la entrada al contexto, y el perfil la prueba con los handlers reales.

## T12 — Integración: Club

Se prueba en la Fase 5: es el punto de entrada, sin contrato propio. También lo recorren los escenarios de la Fase 6.

## Integración

Una fila reúne varios destinos cuando comparten el motivo o el test.

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/api/ReservasApi.java` | `reservar` confirma y `ver` muestra la reserva en otra ejecución, en `ClubIT` | un rechazo va a los errores, con código 1 | reloj, salida y errores | AC1, AC4, AC5 |
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java` | lo guardado se conserva entre ejecuciones, en `ClubIT` | archivo dañado: mensaje sin detalles internos, código 1 | reloj, salida y errores | AC4 |
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` | n/a — solo los conecta; los recorre `ClubIT` | n/a | — | — |
| `reservas/src/main/java/club/reservas/api/ReservasApi.java` → `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java` | arma el comando con los textos y devuelve el número, en `ReservasApiIT` | horario ocupado: respuesta rechazada que lo nombra | reloj y números | AC1, AC2, AC6 |
| `reservas/src/main/java/club/reservas/api/ReservasApi.java` → `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java` | muestra los datos guardados, en `ReservasApiIT` | número que no existe: respuesta rechazada que lo nombra | reloj y números | AC4, AC5 |
| `reservas/src/main/java/club/reservas/api/ReservasApi.java` → `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`, `reservas/src/main/java/club/reservas/application/command/CrearReserva.java`, `reservas/src/main/java/club/reservas/application/query/VerReserva.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaView.java` | n/a — excepción y `record` sin lógica; los recorre `ReservasApiIT` | n/a | — | — |
| `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` | el repositorio real, en `ReservasApiIT`; el unitario usa un doble | archivo dañado: `UncheckedIOException` llega a `Club`, en `ClubIT` | reloj y números | AC1 |
| `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java` → `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`, `reservas/src/main/java/club/reservas/application/command/CrearReserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — `CrearReservaHandlerTest` ya los usa reales | n/a | — | — |
| `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` | el repositorio real, en `ReservasApiIT`; el unitario usa un doble | número que no existe, en `ReservasApiIT` | — | AC4, AC5 |
| `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java` → `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`, `reservas/src/main/java/club/reservas/application/query/VerReserva.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaView.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java` | n/a — `VerReservaHandlerTest` ya los usa reales | n/a | — | — |
| `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java` | se lee lo mismo que se guardó, en el mismo orden y sin tocar las otras agendas, en `AgendasEnArchivoIT` | línea dañada; no se puede leer; no se puede escribir: `UncheckedIOException` | — | AC4 |
| `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java` → `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — `AgendaTest` ya los usa reales | n/a | — | — |
| `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java` | n/a — interfaz | n/a | — | — |
| `reservas/src/main/java/club/reservas/domain/agenda/Horario.java` → `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — excepción; la recorre `HorarioTest` | n/a | — | — |
| `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java` → `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | n/a — `ReservaTest` ya los usa reales | n/a | — | — |
