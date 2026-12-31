# Plan de Implementación: US-004 - Reconocer una reserva por un código fácil de recordar

## Información de la Historia

**US:** US-004
**Título:** Reconocer una reserva por un código fácil de recordar
**Prioridad:** alta
**Puntos:** 3
**Perfil:** hexagonal-ddd-bc
**Patrón:** hexagonal

## Resumen

**Como** socio de un club
**Quiero** que mi reserva tenga un código corto y verla en la agenda con mi nombre
**Para** encontrarla sin haber anotado un número largo

## Diseño

- **El código es una regla del negocio:** cómo se arma y qué sigue a cada uno lo sabe `Codigo`, en el dominio. Deja de venir de afuera como un número al azar.
- **El contador no se guarda.** El siguiente es el mayor ya usado con ese nombre, más uno. Así, un rechazo no gasta número.
- **La agenda separa las reservas nuevas de las guardadas.** Antes, un repositorio reconocía las guardadas porque eran iguales. Con el código corto, dos personas con el mismo nombre que piden el mismo horario tienen reservas iguales, y a las dos se les confirmaba.
- **Si dos personas eligen el mismo a la vez, decide quien guarda.** `Agendas.guardar` rechaza el código repetido y el caso de uso prueba con el siguiente.

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | Primer nombre y contador | T1, T3, T7 |
| AC2 | Mayúsculas y espacios | T2, T4, T5 |
| AC3 | Código y nombre en la agenda | T4, T6 |
| AC4 | Sin códigos repetidos | T2, T3, T5 |
| AC5 | Los números largos siguen valiendo | T2, T5 |

## Tareas

- [x] T1 — Codigo (value_object)
  - `reservas/src/main/java/club/reservas/domain/agenda/Codigo.java`: el código de una reserva
  - Contrato:
    - `Codigo(String prefijo, int orden)`
    - `String Codigo.prefijo(String nombre)` — la primera palabra con alguna letra de la A a la Z, en mayúsculas y sin tildes ni signos; `RESERVA` si no hay ninguna
    - `int Codigo.orden(String prefijo, String numero)` — el orden de un número con ese prefijo; 0 si no lo es
    - `String Codigo.toString()` — `VICTOR-1`
  - Cubre: AC1
- [x] T2 — Agendas (port)
  - `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`: el último código usado y el rechazo de uno repetido
  - `reservas/src/main/java/club/reservas/domain/agenda/CodigoRepetido.java`: otra reserva ya tiene ese número
  - `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`: busca sin distinguir mayúsculas y separa las reservas nuevas de las guardadas
  - `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java`: reconoce su número
  - Contrato:
    - `int Agendas.ultimoOrden(String prefijo)` — el mayor entre todas las agendas; 0 si no hay
    - `Optional<Agenda> Agendas.conReserva(String numero)` — sin distinguir mayúsculas
    - `void Agendas.guardar(Agenda agenda)` — solo las nuevas; además, lanza `CodigoRepetido` si otra reserva ya tiene ese número; no guarda nada
    - `CodigoRepetido(String numero)`
    - `boolean Reserva.tieneNumero(String otro)` — sin distinguir mayúsculas
    - `List<Reserva> Agenda.nuevas()` — las que falta guardar
    - `Optional<Reserva> Agenda.reserva(String numero)` — sin distinguir mayúsculas
  - Cubre: AC2, AC4, AC5
- [x] T3 — CrearReservaHandler (command_handler)
  - `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`: arma el código y prueba con otro si ya lo tomaron
  - Contrato:
    - `CrearReservaHandler(Agendas agendas, Clock reloj)`
    - `String CrearReservaHandler.ejecutar(CrearReserva comando)` — el código; lanza `PedidoRechazado` también si después de 100 intentos sigue repetido
  - Cubre: AC1, AC4
- [x] T4 — Consultas (query_handler)
  - `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`: ignora los espacios alrededor
  - `reservas/src/main/java/club/reservas/application/query/VerAgendaHandler.java`: agrega el código y el nombre
  - `reservas/src/main/java/club/reservas/application/query/VerAgendaView.java`: ídem
  - Contrato:
    - `VerReservaView VerReservaHandler.ejecutar(VerReserva consulta)`
    - `VerAgendaView VerAgendaHandler.ejecutar(VerAgenda consulta)` — `Turno(LocalTime desde, LocalTime hasta, String numero, String nombre)`
  - Cubre: AC2, AC3
- [x] T5 — Repositorios (repository)
  - `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java`: cumple el contrato de T2
  - `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java`: ídem
  - Contrato: ninguno — el de `Agendas`, en T2
  - Cubre: AC2, AC4, AC5
- [x] T6 — ReservasApi (api)
  - `reservas/src/main/java/club/reservas/api/ReservasApi.java`: el código y el nombre de cada horario ocupado
  - Contrato:
    - `Dia ReservasApi.agenda(String recurso, String fecha)` — con `Turno(LocalTime desde, LocalTime hasta, String numero, String nombre)`
  - Cubre: AC3
- [x] T7 — Integración: Club (bootstrap)
  - `bootstrap/src/main/java/club/bootstrap/Club.java`: ya no genera los números
  - Contrato: ninguno — conecta los objetos
  - Cubre: AC1

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `ReservasConfig` y `OfertaTest` (`../reservas-web`) | sí | adaptar a los cambios, sin cambiar lo que muestra |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** ninguna
