# Cambios

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [Sin publicar]

### Agregado

- [US-001] Reservar un recurso: reserva un recurso para un día y un horario, rechaza las superposiciones y muestra una reserva por su número.
- [US-002] Compartir las reservas en una base de datos: con la variable `CLUB_DB`, varias computadoras usan las mismas reservas en PostgreSQL, sin confirmar dos que se superpongan.
- [US-003] Ver los horarios ocupados de un día: el comando `agenda` los muestra antes de reservar.
- [US-004] Reconocer una reserva por un código fácil de recordar: el número pasa a ser como `VICTOR-1`, y `agenda` lo muestra con el nombre de quien reservó. Los números largos de antes siguen sirviendo.

### Corregido

- [US-003] Con el archivo, dos reservas hechas a la vez podían superponerse o perderse. Ahora se guardan de a una.
- [US-004] Con el archivo, consultar mientras otra persona guardaba podía mostrar que no había reservas, o fallar.
