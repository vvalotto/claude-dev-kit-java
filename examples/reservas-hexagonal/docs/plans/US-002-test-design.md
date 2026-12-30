# Diseño de tests — US-002

## T1 — Agendas

trivial — interfaz. Lo que promete `guardar` se prueba con cada repositorio.

## T2 — AgendasPostgres

Se prueba en la Fase 5: usa una base de datos.

## T3 — Integración: Club

Se prueba en la Fase 5: es el punto de entrada, sin contrato propio. También lo recorren los escenarios de la Fase 6.

## Integración

El PostgreSQL de los tests es real: Maven lo descarga y los tests lo arrancan y lo apagan.

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java`, `reservas/src/main/java/club/reservas/infrastructure/persistence/BaseNoDisponible.java` | con una dirección usa la base, en `ClubIT`; la recorren los escenarios | la base no responde: mensaje y código 1, en `ClubIT` | reloj, salida y errores | AC1, AC3 |
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasEnArchivo.java` | sin dirección, o vacía, usa el archivo, en `ClubIT` | archivo dañado, en `ClubIT` (US-001) | reloj, salida y errores | AC1 |
| `bootstrap/src/main/java/club/bootstrap/Club.java` → `reservas/src/main/java/club/reservas/api/ReservasApi.java`, `reservas/src/main/java/club/reservas/application/command/CrearReservaHandler.java`, `reservas/src/main/java/club/reservas/application/query/VerReservaHandler.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` | n/a — sin cambios en esta US; los recorre `ClubIT` (US-001) | n/a | — | — |
| `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java`, `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java`, `reservas/src/main/java/club/reservas/domain/agenda/Horario.java`, `reservas/src/main/java/club/reservas/domain/agenda/Reserva.java` | se lee lo que se guardó, en el mismo orden; guardar conserva lo que agregó otro, en `AgendasPostgresIT` | la base rechaza un dato al guardar: `BaseNoDisponible` | — | AC1 |
| `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java` → `reservas/src/main/java/club/reservas/domain/agenda/ReservaRechazada.java` | otro reservó después de la lectura: se rechaza y no se guarda | n/a — es la falla | — | AC2 |
| `reservas/src/main/java/club/reservas/infrastructure/persistence/AgendasPostgres.java` → `reservas/src/main/java/club/reservas/infrastructure/persistence/BaseNoDisponible.java` | n/a — excepción | la base no responde: el mensaje no muestra la contraseña | — | AC3 |
| `reservas/src/main/java/club/reservas/domain/agenda/Agendas.java` → `reservas/src/main/java/club/reservas/domain/agenda/Agenda.java` | n/a — interfaz | n/a | — | — |
