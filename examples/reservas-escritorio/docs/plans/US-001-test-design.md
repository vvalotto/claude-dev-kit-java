# Diseño de tests: US-001

Los controladores se prueban con las reglas reales y las reservas en memoria (`ClubDePrueba`): club de 8 a 12, a las 09:30 del 15/03/2027. Lo que va en segundo plano espera a que el test lo haga avanzar.

## T1 — Trabajo en segundo plano

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| trabajo | termina bien | devuelve «listo» | corre en el fondo; el resultado llega en la pantalla | `trabajaEnElFondoYEntregaEnLaPantalla` |
| trabajo | falla | error «sin disco» | el motivo llega en la pantalla | `unErrorTambienSeEntregaEnLaPantalla` |
| trabajo | falla sin texto | error sin mensaje | el nombre del error | `unErrorSinTextoIgualDiceQuePaso` |

## T2 — Avisos entre paneles

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| quienes escuchan | varios | dos para elegir, uno para cambiar | se avisa a todos | `avisaATodosLosQueEscuchan` |
| quienes escuchan | ninguno | sin registrar | no pasa nada | `sinNadieQueEscucheNoPasaNada` |

## T3 — Oferta

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| ocupados y ahora | libre, ocupada, pasada, pasada con reserva, dos en una hora | tres turnos, 09:01 | cada una con su texto, código y nombre | `distingueLibreOcupadaYPasada` |
| ocupados y ahora | límite: justo a la hora; turno pegado | 09:00; turno de 9 a 10 | libre | `enElLimiteTodaviaSePuedeReservar` |
| abre, cierra | fuera de rango, iguales, al revés | -1 a 10, 10 a 10, 11 a 10, 8 a 24 | error | `rechazaUnHorarioImposible` |
| canchas, abre, cierra | límite; ninguna cancha | 0 a 23; lista vacía | vale; error | `aceptaElHorarioMasAmplioPeroNoUnClubSinCanchas` |

## T4 — Día escrito

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| texto | con ceros, sin ceros y con espacios, día que no existe, no es una fecha, vacío | 16/03/2027, « 6/4/2027 », 30/02/2027, «mañana», «» | la fecha, o la anterior | `siNoEsUnaFechaQuedaLaAnterior` |
| día | ninguno | null | texto vacío | `sinDiaNoHayTexto` |

## T5 — Panel de horarios

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| inicio | normal | abrir | primera cancha, hoy; aviso mientras busca | `empiezaConLaPrimeraCanchaYElDiaDeHoy` |
| cancha y día | otros, con un horario elegido | cancha-2, mañana | se suelta el elegido | `cambiarDeCanchaSueltaElHorarioElegido` |
| franja | pasada, libre | 8 y 10 | solo se elige la libre | `eligeSoloUnHorarioLibre` |
| cambio | el elegido sigue libre | otra persona reserva las 11 | lo conserva y muestra la reserva | `alCambiarLasReservasConservaElElegidoSiSigueLibre` |
| cambio | el elegido se ocupó | otra persona reserva las 10 | lo suelta y avisa | `alCambiarLasReservasSueltaElElegidoSiSeOcupo` |
| orden | se elige mientras se busca | elegir antes de la respuesta | no se pierde | `loElegidoMientrasSeBuscaNoSePierde` |
| orden | la primera respuesta llega última | dos pedidos | queda la del segundo | `unaRespuestaQueLlegaTardeNoSeMuestra` |
| reservas | no se pueden leer; después sí | error de lectura | motivo; al reintentar, los horarios | `siNoSePuedeLeerLoDiceYSePuedeReintentar` |
| cancha | la rechaza el negocio | sin nombre | motivo, sin horarios | `siElNegocioRechazaElPedidoMuestraElMotivo` |

La vista se prueba en la Fase 5: necesita la ventana.

## T6 — Panel para reservar

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| horario | ninguno | confirmar sin elegir | no pasa nada | `sinHorarioNoSePuedeConfirmar` |
| horario y nombre | válidos | 10 a 11, «Ana Paz» | código; panel vacío; aviso de cambio | `reservaYQuedaListoParaOtraPersona` |
| orden | confirmar dos veces | antes de terminar | una sola reserva | `mientrasGuardaNoSePuedeConfirmarDeNuevo` |
| orden | elegir otro horario mientras guarda | 11 a 12 | se conserva el nuevo | `siMientrasGuardaSeEligeOtroHorarioLoConserva` |
| horario | ocupado por otra persona | 10 a 11 | motivo; nombre conservado; aviso de cambio | `unRechazoMuestraElMotivoYConservaElNombre` |
| nombre | en blanco | « » | motivo del negocio | `sinNombreDiceQueFalta` |
| reservas | no se pueden guardar; después sí | error | motivo; al reintentar, la reserva | `siNoSePuedeGuardarLoDiceYSePuedeReintentar` |
| mensaje | elegir otro horario; soltar el elegido | tras un rechazo | se borra; se conserva | `elMensajeSeBorraAlElegirPeroNoAlSoltar` |

La vista se prueba en la Fase 5: necesita la ventana.

## T7 — Aplicación

Se prueba en la Fase 5: necesita la ventana.

## Integración

La ventana real, con una pantalla en memoria. TestFX hace clic y escribe.

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `src/main/java/mostrador/app/Ajustes.java` → `src/main/java/mostrador/ui/agenda/Oferta.java` | n/a — `MostradorAppIT` ya usa `Oferta` real | n/a | — | — |
| `src/main/java/mostrador/app/Main.java` → `src/main/java/mostrador/app/MostradorApp.java` | n/a — una sola línea; se prueba al abrir la aplicación | n/a | — | — |
| `src/main/java/mostrador/app/MostradorApp.java` → `src/main/java/mostrador/app/Ajustes.java`, `src/main/java/mostrador/app/Ventana.java`, `src/main/java/mostrador/ui/agenda/Oferta.java`, `src/main/java/mostrador/ui/tasks/Tasks.java` | la aplicación completa muestra una reserva de su archivo, en `MostradorAppIT` | n/a — el error de lectura está en los escenarios | carpeta temporal | AC1 |
| `src/main/java/mostrador/app/Ventana.java` → `src/main/java/mostrador/ui/agenda/AgendaController.java`, `src/main/java/mostrador/ui/agenda/AgendaModel.java`, `src/main/java/mostrador/ui/agenda/AgendaView.java`, `src/main/java/mostrador/ui/agenda/Franja.java`, `src/main/java/mostrador/ui/agenda/Oferta.java`, `src/main/java/mostrador/ui/alta/AltaController.java`, `src/main/java/mostrador/ui/alta/AltaModel.java`, `src/main/java/mostrador/ui/alta/AltaView.java`, `src/main/java/mostrador/ui/events/ClubEvents.java`, `src/main/java/mostrador/ui/tasks/Tasks.java` | reserva completa solo con el teclado, con el foco en cada paso, en `VentanaIT` | día mal escrito; nombre que se intenta cambiar mientras se guarda | archivo de reservas, reloj, segundo plano | AC1, AC2, AC4, AC5, AC7 |
| `src/main/java/mostrador/ui/agenda/AgendaController.java` → `src/main/java/mostrador/ui/agenda/AgendaModel.java`, `src/main/java/mostrador/ui/agenda/Franja.java`, `src/main/java/mostrador/ui/agenda/Oferta.java`, `src/main/java/mostrador/ui/events/ClubEvents.java`, `src/main/java/mostrador/ui/events/Turno.java`, `src/main/java/mostrador/ui/tasks/Tasks.java` | n/a — `AgendaControllerTest` ya los usa reales | n/a | — | — |
| `src/main/java/mostrador/ui/agenda/AgendaModel.java` → `src/main/java/mostrador/ui/agenda/Franja.java`, `src/main/java/mostrador/ui/events/Turno.java` | n/a — `AgendaControllerTest` ya los usa reales | n/a | — | — |
| `src/main/java/mostrador/ui/agenda/AgendaView.java` → `src/main/java/mostrador/ui/agenda/AgendaModel.java`, `src/main/java/mostrador/ui/agenda/FechaCorta.java`, `src/main/java/mostrador/ui/agenda/Franja.java` | se ven los horarios y vuelve el día anterior si se escribe mal, en `VentanaIT` | n/a — solo dibuja | archivo de reservas, reloj, segundo plano | AC1, AC7 |
| `src/main/java/mostrador/ui/agenda/Oferta.java` → `src/main/java/mostrador/ui/agenda/Franja.java` | n/a — `OfertaTest` ya usa `Franja` real | n/a | — | — |
| `src/main/java/mostrador/ui/alta/AltaController.java` → `src/main/java/mostrador/ui/alta/AltaModel.java`, `src/main/java/mostrador/ui/events/ClubEvents.java`, `src/main/java/mostrador/ui/events/Turno.java`, `src/main/java/mostrador/ui/tasks/Tasks.java` | n/a — `AltaControllerTest` ya los usa reales | n/a | — | — |
| `src/main/java/mostrador/ui/alta/AltaModel.java` → `src/main/java/mostrador/ui/events/Turno.java` | n/a — `AltaControllerTest` ya lo usa real | n/a | — | — |
| `src/main/java/mostrador/ui/alta/AltaView.java` → `src/main/java/mostrador/ui/alta/AltaModel.java` | no se puede cambiar el nombre ni confirmar mientras se guarda, en `VentanaIT` | n/a — solo dibuja | archivo de reservas, reloj, segundo plano | AC2, AC5, AC7 |
| `src/main/java/mostrador/ui/events/ClubEvents.java` → `src/main/java/mostrador/ui/events/Turno.java` | n/a — `ClubEventsTest` ya usa `Turno` real | n/a | — | — |

La base PostgreSQL se prueba en el módulo de reservas.

## Verificación manual

| AC | Motivo | Cómo verificarlo a mano |
|---|---|---|
| AC7 | cómo se ve el foco depende de cada sistema | abrir la ventana y reservar sin tocar el mouse: Tab, espacio, el nombre y Enter; se ve en todo momento qué control está activo |
