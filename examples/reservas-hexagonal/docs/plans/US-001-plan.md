# Plan de Implementación: US-001 - Reservar un recurso

## Información de la Historia

**US:** US-001
**Título:** Reservar un recurso
**Prioridad:** alta
**Puntos:** 5
**Perfil:** hexagonal-ddd-bc
**Patrón:** hexagonal

## Resumen

**Como** socio de un club
**Quiero** reservar un recurso, como una cancha, para un día y un horario
**Para** usarlo sin superponerme con otra persona

## Diseño

- **El agregado es la agenda de un recurso en un día**, no la reserva. La regla «dos reservas no se superponen» habla de varias reservas a la vez, así que tiene que cuidarla quien las conoce a todas. Con la reserva como agregado, la regla quedaría en el handler.
- **La reserva es un `record` inmutable** dentro de la agenda. No tiene comportamiento propio en esta historia.
- **Sin eventos de dominio:** ningún criterio pide avisarle a nadie.
- **Sin módulo `shared`:** hay un solo contexto.

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | `reservar` confirma y muestra el número | T3, T4, T5, T6, T7, T11, T12 |
| AC2 | Rechaza reservas superpuestas | T2, T4, T7, T11 |
| AC3 | Rechaza reservas que empiezan en el pasado | T4, T7, T11 |
| AC4 | `ver` muestra una reserva guardada | T5, T8, T9, T10, T11, T12 |
| AC5 | `ver` informa que el número no existe | T9, T11 |
| AC6 | Rechaza datos inválidos y los nombra | T2, T3, T4, T11 |

## Tareas

- [x] T1 — Módulo reservas (módulo)
  - `reservas/pom.xml`: módulo del contexto, sin bibliotecas propias
  - `pom.xml`: suma el módulo
  - `bootstrap/pom.xml`: depende de `reservas`
  - Contrato: ninguno — solo configuración
  - Cubre: AC1, AC4
- [x] T2 — Horario (value_object)
  - `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`: desde y hasta, dentro de un día
  - `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java`: error del negocio, con el motivo para el usuario
  - Contrato:
    - `Horario(LocalTime desde, LocalTime hasta)` — lanza `ReservaRechazada` si `hasta` no es posterior a `desde`; el mensaje nombra el horario
    - `boolean Horario.seSuperponeCon(Horario otro)` — dos horarios seguidos no se superponen
    - `String Horario.toString()` — `10:00 a 11:00`
    - `ReservaRechazada(String motivo)`
  - Cubre: AC2, AC6
- [x] T3 — Reserva (value_object)
  - `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`: número, horario y nombre de quien reservó
  - Contrato:
    - `Reserva(String numero, Horario horario, String nombre)` — lanza `ReservaRechazada` si el nombre está vacío o tiene solo espacios
  - Cubre: AC1, AC6
- [x] T4 — Agenda (aggregate)
  - `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`: reservas de un recurso en un día; impide que se superpongan
  - Contrato:
    - `Agenda(String recurso, LocalDate fecha, List<Reserva> reservas)` — lanza `ReservaRechazada` si el recurso está vacío o tiene solo espacios
    - `void Agenda.reservar(Reserva reserva, LocalDateTime ahora)` — lanza `ReservaRechazada` si empieza antes de `ahora` o si se superpone con otra; el mensaje nombra el horario ocupado. Si rechaza, la agenda no cambia
    - `Optional<Reserva> Agenda.reserva(String numero)`
    - `String Agenda.recurso()`
    - `LocalDate Agenda.fecha()`
    - `List<Reserva> Agenda.reservas()` — copia, en el orden en que se hicieron
  - Cubre: AC1, AC2, AC3, AC6
- [x] T5 — Agendas (port)
  - `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`: dónde se guardan las agendas
  - Contrato:
    - `Agenda Agendas.de(String recurso, LocalDate fecha)` — vacía si todavía no hay reservas
    - `Optional<Agenda> Agendas.conReserva(String numero)`
    - `void Agendas.guardar(Agenda agenda)`
  - Cubre: AC1, AC4
- [x] T6 — CrearReserva (command)
  - `reservas/src/main/java/club/reservas/application/command/CrearReserva.java`: datos del pedido
  - Contrato:
    - `CrearReserva(String recurso, LocalDate fecha, LocalTime desde, LocalTime hasta, String nombre)`
  - Cubre: AC1
- [x] T7 — CrearReservaHandler (command_handler)
  - `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`: caso de uso
  - `reservas/src/main/java/club/reservas/application/PedidoRechazado.java`: error que ve la `api`, que no conoce el dominio
  - Contrato:
    - `CrearReservaHandler(Agendas agendas, Supplier<String> numeros, Clock reloj)`
    - `String CrearReservaHandler.ejecutar(CrearReserva comando)` — devuelve el número; lanza `PedidoRechazado` con el motivo si el dominio rechaza, y no guarda
    - `PedidoRechazado(String motivo)`, `PedidoRechazado(String motivo, RuntimeException causa)`
  - Cubre: AC1, AC2, AC3
- [x] T8 — VerReserva (query)
  - `reservas/src/main/java/club/reservas/application/query/VerReserva.java`: número que se consulta
  - `reservas/src/main/java/club/reservas/application/query/VerReservaView.java`: datos que se muestran
  - Contrato:
    - `VerReserva(String numero)`
    - `VerReservaView(String numero, String recurso, LocalDate fecha, String horario, String nombre)`
  - Cubre: AC4
- [x] T9 — VerReservaHandler (query_handler)
  - `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`: consulta
  - Contrato:
    - `VerReservaHandler(Agendas agendas)`
    - `VerReservaView VerReservaHandler.ejecutar(VerReserva consulta)` — lanza `PedidoRechazado` si el número no existe; el mensaje lo nombra
  - Cubre: AC4, AC5
- [x] T10 — AgendasEnArchivo (repository)
  - `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java`: una línea por reserva
  - Contrato:
    - `AgendasEnArchivo(Path archivo)` — el archivo puede no existir todavía
    - `Agenda AgendasEnArchivo.de(String recurso, LocalDate fecha)` — lanza `UncheckedIOException` si no puede leer
    - `Optional<Agenda> AgendasEnArchivo.conReserva(String numero)` — ídem
    - `void AgendasEnArchivo.guardar(Agenda agenda)` — reemplaza las reservas de esa agenda y conserva las demás; lanza `UncheckedIOException` si no puede escribir
  - Cubre: AC4
- [x] T11 — ReservasApi (api)
  - `reservas/src/main/java/club/reservas/api/ReservasApi.java`: recibe textos, los convierte y arma la respuesta
  - Contrato:
    - `ReservasApi(CrearReservaHandler crear, VerReservaHandler ver)`
    - `Respuesta ReservasApi.reservar(String recurso, String fecha, String desde, String hasta, String nombre)`
    - `Respuesta ReservasApi.ver(String numero)`
    - `Respuesta(boolean aceptada, String texto)` — `record` dentro de `ReservasApi`
  - Cubre: AC1, AC2, AC3, AC4, AC5, AC6
- [x] T12 — Integración: Club (bootstrap)
  - `bootstrap/src/main/java/club/bootstrap/Club.java`: conecta los adaptadores y atiende `reservar` y `ver`
  - Contrato: ninguno — conecta los objetos y elige la operación
  - Cubre: AC1, AC4

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| Módulo `reservas` | no | crear |
| `Club` (`bootstrap/src/main/java/club/bootstrap/Club.java`) | sí | modificar |
| `ArquitecturaTest` (`bootstrap/src/test/java/club/bootstrap/ArquitecturaTest.java`) | sí | reutilizar, sin cambios |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** ninguna
