# Plan de Implementación: US-001 - Reservar desde el mostrador

## Información de la Historia

**US:** US-001
**Título:** Reservar desde el mostrador
**Prioridad:** alta
**Puntos:** 5
**Perfil:** javafx-mvc
**Patrón:** mvc

## Resumen

**Como** persona que atiende el mostrador del club
**Quiero** ver los horarios y reservar desde una ventana
**Para** atender a quien llama por teléfono o se acerca, sin abrir el navegador

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | Horarios de una cancha en un día | T3, T4, T5 |
| AC2 | Reserva y la lista se actualiza sola | T2, T5, T6 |
| AC3 | Motivo del rechazo y nombre conservado | T2, T5, T6 |
| AC4 | Solo un horario libre, y uno elegido para confirmar | T5, T6 |
| AC5 | La ventana responde mientras se guarda | T1, T6 |
| AC6 | Errores a la vista y reintento | T1, T5, T6 |
| AC7 | Uso completo con el teclado | T4, T5, T6 |

## Tareas

- [x] T1 — Trabajo en segundo plano (tasks)
  - `src/main/java/mostrador/ui/tasks/Tasks.java`: hace lo que puede tardar y entrega el resultado en el hilo de la ventana
  - Contrato:
    - `Tasks(Executor fondo, Executor pantalla)`
    - `<T> void Tasks.run(Supplier<T> trabajo, Consumer<T> listo, Consumer<String> fallo)` — `trabajo` corre en `fondo`; `listo` o `fallo`, con el motivo, en `pantalla`
  - Cubre: AC5, AC6
- [x] T2 — Avisos entre paneles (events)
  - `src/main/java/mostrador/ui/events/ClubEvents.java`: qué horario se eligió y cuándo cambiaron las reservas
  - `src/main/java/mostrador/ui/events/Turno.java`: cancha, día y hora elegidos
  - Contrato:
    - `void ClubEvents.alElegir(Consumer<Turno> accion)`, `void ClubEvents.elegir(Turno turno)`
    - `void ClubEvents.alCambiar(Runnable accion)`, `void ClubEvents.cambiar()`
    - `Turno(String cancha, LocalDate dia, LocalTime desde, LocalTime hasta)`; `Turno.NINGUNO` si no hay uno elegido
  - Cubre: AC2, AC3
- [x] T3 — Oferta (view_model)
  - `src/main/java/mostrador/ui/agenda/Oferta.java`: canchas y horas de apertura
  - `src/main/java/mostrador/ui/agenda/Franja.java`: una hora del día y si se puede reservar
  - Contrato:
    - `Oferta(List<String> canchas, int abre, int cierra)` — lanza `IllegalArgumentException` si no hay canchas o si no se cumple 0 ≤ abre < cierra ≤ 23
    - `List<Franja> Oferta.franjas(LocalDate dia, List<ReservasApi.Turno> ocupados, LocalDateTime ahora)` — una por hora: libre, ocupada con código y nombre, o pasada
    - `String Franja.texto()` — «10:00 a 11:00 · Ocupado · ANA-1, Ana Paz»
  - Cubre: AC1
- [x] T4 — Día escrito (view_model)
  - `src/main/java/mostrador/ui/agenda/FechaCorta.java`: lee y escribe un día como 15/03/2027
  - Contrato:
    - `String FechaCorta.texto(LocalDate dia)`
    - `LocalDate FechaCorta.dia(String texto, Supplier<LocalDate> anterior)` — el anterior si lo escrito no es una fecha
  - Cubre: AC1, AC7
- [x] T5 — Panel de horarios (model, controller, view)
  - `src/main/java/mostrador/ui/agenda/AgendaModel.java`: cancha, día, horarios, elegido y aviso
  - `src/main/java/mostrador/ui/agenda/AgendaController.java`: busca los horarios y decide cuál queda elegido
  - `src/main/java/mostrador/ui/agenda/AgendaView.java`: cancha, día y un botón por hora
  - Contrato:
    - `void AgendaController.empezar()` — busca los horarios de la cancha y el día actuales
    - `void AgendaController.ver(String cancha, LocalDate dia)` — suelta el elegido y busca
    - `void AgendaController.elegir(Franja franja)` — solo si está libre
    - `void AgendaView.mostrar(AgendaModel modelo)`
  - Cubre: AC1, AC2, AC3, AC4, AC6, AC7
- [x] T6 — Panel para reservar (model, controller, view)
  - `src/main/java/mostrador/ui/alta/AltaModel.java`: horario elegido, nombre, estado del pedido y mensaje
  - `src/main/java/mostrador/ui/alta/AltaController.java`: hace la reserva
  - `src/main/java/mostrador/ui/alta/AltaView.java`: formulario
  - Contrato:
    - `void AltaController.escribir(String nombre)`
    - `void AltaController.confirmar()` — nada si no hay horario elegido o ya se está guardando; al terminar, bien o mal, avisa que hubo un cambio
    - `void AltaView.mostrar(AltaModel modelo)`
  - Cubre: AC2, AC3, AC4, AC5, AC6, AC7
- [x] T7 — Aplicación (window, settings, application)
  - `src/main/java/mostrador/app/Ventana.java`: crea los paneles y los conecta
  - `src/main/java/mostrador/app/Ajustes.java`: lee la configuración y conecta el módulo de reservas
  - `src/main/java/mostrador/app/MostradorApp.java`: abre la ventana y termina lo pendiente al cerrarla
  - `src/main/java/mostrador/app/Main.java`: punto de entrada
  - `src/main/resources/mostrador/app/club.properties`: canchas y horario del club
  - `src/main/resources/mostrador/app/mostrador.css`: colores y tamaños
  - Contrato:
    - `Ventana(ReservasApi reservas, Oferta oferta, Clock reloj, Tasks tasks)`; `Scene Ventana.escena()`
    - `Oferta Ajustes.oferta()`
    - `ReservasApi Ajustes.reservas(String base, Path archivo, Clock reloj)` — PostgreSQL si `base` tiene una dirección; si no, el archivo
  - Cubre: AC1, AC2

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `ReservasApi` (`club.reservas.api`, del módulo `ar.edu.ejemplo:reservas`) | sí | reutilizar, sin cambios |

**Historias bloqueantes:** US-004 de `../reservas-hexagonal`, ya terminada: código y nombre en los horarios ocupados
**Librerías nuevas:** ninguna; las trae la plantilla del `pom.xml`
