# Diseño de tests: US-002

## Verificación manual

| AC | Motivo | Cómo verificarlo a mano |
|---|---|---|
| AC5 (nombre largo) | depende de cómo se ve la página; el nombre con HTML sí tiene escenario | con el navegador a 375 píxeles de ancho, abrir un día con dos reservas: una con un nombre largo de varias palabras y otra con uno de 80 letras sin espacios. El nombre baja de renglón, nada queda cortado y la página no se desplaza hacia el costado |

## T1 — Reservas de cada franja

Horario de los casos: de 8 a 11.

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `Franja(desde, hasta, estado, reservas)` | reservas: lista que después cambia (`noCambiaSiCambiaLaListaRecibida`); intento de modificar la guardada (`susReservasNoSePuedenModificar`) | n/a — no depende del tamaño | ninguno |
| `Oferta.franjas(dia, ocupados, ahora)`: reservas de cada franja | turno de varias horas, dos horas a medias, dentro de una hora, más largo que el día (`cadaHoraTraeLaReservaQueLaToca`); varios turnos en una hora, en el orden recibido (`unaHoraConVariasReservasLasTraeTodasEnElOrdenRecibido`); hora ya pasada con reserva (`unaHoraPasadaTambienTraeSuReserva`) | turno pegado antes y pegado después: no tocan la hora; sin turnos: lista vacía (`ofreceUnaFranjaPorHora`) | ninguno; `ahora` es un parámetro |
| `Oferta.franjas(dia, ocupados, ahora)`: estado | igual que en la US-001, cuyos tests siguen valiendo | ídem | ninguno |

### Caja blanca

Los casos de caja negra ya recorren todas las líneas y ramas de `Oferta.franjas` (hora pasada, ocupada y libre; cero, uno y varios turnos). No se agregan casos.

## T2 — Estilos de las reservas

Se mira en el navegador: ver «Verificación manual».

## T3 — Lista de horarios

Se prueba en la Fase 5: necesita el servidor web.

## Integración

El sitio completo, en un puerto libre, con el módulo de reservas real y HtmlUnit.

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `src/main/java/sitio/reservas/web/Oferta.java` → `src/main/java/sitio/reservas/web/Franja.java` | n/a — `OfertaTest` ya usa `Franja` real | n/a | — | AC1, AC2, AC4 |
| `src/main/java/sitio/reservas/web/Oferta.java` → borde:módulo de reservas | la lista muestra código y nombre (`unaHoraOcupadaNoSeOfreceYDiceQuienReservo`); cada código abre su reserva (`cadaCodigoLlevaASuReserva`); la hora pasada también la muestra (`unaHoraPasadaMuestraSuReservaYNoSeOfrece`) | un nombre con HTML se ve escrito (`unNombreConHtmlSeVeEscritoEnLaLista`); si falla el archivo, 500 sin detalles (US-001) | archivo de reservas, reloj | AC1, AC2, AC3, AC4, AC5 |
