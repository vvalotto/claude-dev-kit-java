# Diseño de tests: US-001

## T1 — Conexión con el negocio

Se prueba en la Fase 5: necesita el servidor web.

## T2 — Oferta

Horario de los casos: de 8 a 11, salvo que se indique otro.

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| canchas | nula o vacía | null, lista vacía | error que nombra `club.canchas` | `rechazaUnClubSinCanchas` |
| abre, cierra | fuera de rango, iguales, al revés | -1 a 10, 10 a 10, 11 a 10, 8 a 24 | error | `rechazaUnHorarioImposible` |
| abre, cierra | límite: el más largo | 0 a 23 | 23 franjas, la última termina 23:00 | `aceptaElHorarioMasLargo` |
| cancha | configurada / no | "cancha-2" / "cancha-9" | sí / no | `conoceSusCanchas` |
| ocupados | ninguno | lista vacía | tres horas libres | `ofreceUnaFranjaPorHora` |
| ocupados | hora justa, dos a medias, pegado antes, pegado después, más largo que el día, dentro de una hora | ver el test | se ocupa cada hora que comparte algún momento | `marcaLasHorasQueTocaUnTurno` |
| ahora | un minuto antes, justo al empezar, un minuto después, otro día | 08:59, 09:00, 09:01, día siguiente | pasada si ya empezó | `marcaLasHorasQueYaEmpezaron` |
| ocupados y ahora | pasada y ocupada a la vez | 8 a 9, al otro día | pasada | `unaHoraPasadaYOcupadaSeMuestraPasada` |
| estado | los tres | libre, ocupada, pasada | se reserva solo la libre; cada uno con su texto | `soloSeReservaUnaHoraLibre`, `cadaEstadoTieneSuTexto` |

## T3 — ReservaForm

Se prueba en la Fase 5: necesita el servidor web.

## T4 — Diseño común

Se prueba en la Fase 5: necesita el servidor web.

## T5 — Páginas

Se prueba en la Fase 5: necesita el servidor web.

## T6 — ReservasController

Se prueba en la Fase 5: necesita el servidor web.

## T7 — Configuración

Se prueba en la Fase 5: necesita el servidor web.

## Integración

El sitio completo, en un puerto libre, con el módulo de reservas real. HtmlUnit completa los formularios.

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `src/main/java/sitio/reservas/web/ReservasController.java` → `src/main/java/sitio/reservas/web/Oferta.java`, `src/main/java/sitio/reservas/web/ReservaForm.java` | página de inicio, reserva con redirección, consulta por número, en `ReservasControllerIT` | 400, 404 y 422 con su motivo; datos conservados; 403 sin el dato de CSRF; 500 sin detalles | archivo de reservas, reloj | AC1, AC2, AC3, AC4, AC5 |
| `src/main/java/sitio/reservas/web/Oferta.java` → `src/main/java/sitio/reservas/web/Franja.java` | n/a — `OfertaTest` ya usa `Franja` real | n/a | — | — |

`ReservasConfigIT` prueba que se elija el archivo o la base según la configuración, sin conectarse. La base real se prueba en el módulo de reservas.

## Verificación manual

| AC | Motivo | Cómo verificarlo a mano |
|---|---|---|
| AC7 | depende de cómo se ve la página | con el navegador a 375 píxeles de ancho: nada queda cortado; con la tecla Tab se llega a cada enlace y campo, y se ve cuál está activo |
