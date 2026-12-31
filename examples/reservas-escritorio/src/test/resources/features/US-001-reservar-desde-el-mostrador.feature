Feature: Reservar desde el mostrador (US-001)
  Como persona que atiende el mostrador del club
  Quiero ver los horarios y reservar desde una ventana
  Para atender a quien llama por teléfono o se acerca, sin abrir el navegador

  Background:
    Given un club con cancha-1 y cancha-2, abierto de 8 a 12
    And que son las 09:30 del 15/03/2027
    And que hoy "cancha-1" está reservada de "11:00" a "12:00" por "Beto Sosa"

  Scenario: AC1 — muestra los horarios de hoy de la primera cancha
    When abro la ventana
    Then veo los horarios:
      | 08:00 a 09:00 · Ya pasó                       |
      | 09:00 a 10:00 · Ya pasó                       |
      | 10:00 a 11:00 · Libre                         |
      | 11:00 a 12:00 · Ocupado · BETO-1, Beto Sosa   |

  Scenario: AC1 — muestra otra cancha y otro día
    When abro la ventana
    And elijo la cancha "cancha-2" y el día "16/03/2027"
    Then veo los horarios:
      | 08:00 a 09:00 · Libre |
      | 09:00 a 10:00 · Libre |
      | 10:00 a 11:00 · Libre |
      | 11:00 a 12:00 · Libre |

  Scenario: AC2 — reserva y el horario pasa a ocupado
    When abro la ventana
    And elijo las "10:00", escribo "Ana Paz" y confirmo
    Then veo el mensaje "Reserva confirmada: ANA-1"
    And el horario de las "10:00" dice "10:00 a 11:00 · Ocupado · ANA-1, Ana Paz"

  Scenario: AC3 — muestra el motivo del rechazo y cómo quedaron los horarios
    When abro la ventana
    But otra persona reserva hoy "cancha-1" de "10:00" a "11:00" a nombre de "Caro"
    And elijo las "10:00", escribo "Ana Paz" y confirmo
    Then veo el mensaje "cancha-1 ya está reservado el 2027-03-15 de 10:00 a 11:00"
    And el nombre sigue siendo "Ana Paz"
    And el horario de las "10:00" dice "10:00 a 11:00 · Ocupado · CARO-1, Caro"

  Scenario: AC4 — solo se elige un horario libre y se confirma con uno elegido
    When abro la ventana
    Then no puedo elegir las "08:00" ni las "11:00"
    And no puedo confirmar
    When elijo las "10:00"
    Then puedo confirmar

  Scenario: AC5 — mientras se guarda, la ventana responde y no se confirma otra vez
    When abro la ventana
    And confirmo las "10:00" para "Ana Paz" y el guardado demora
    Then no puedo confirmar
    And puedo escribir otro día
    When el guardado termina
    Then veo el mensaje "Reserva confirmada: ANA-1"

  Scenario: AC6 — avisa que no se pueden leer las reservas y permite reintentar
    Given que las reservas no se pueden leer ni guardar
    When abro la ventana
    Then veo el aviso "No se pudo leer reservas.txt"
    When el problema se resuelve y actualizo
    Then el horario de las "10:00" dice "10:00 a 11:00 · Libre"

  Scenario: AC6 — avisa que no se pudo guardar y permite reintentar
    When abro la ventana
    And las reservas dejan de poder leerse y guardarse
    And elijo las "10:00", escribo "Ana Paz" y confirmo
    Then veo el mensaje "No se pudo leer reservas.txt"
    And el nombre sigue siendo "Ana Paz"
    When el problema se resuelve y actualizo
    And elijo las "10:00" y confirmo
    Then veo el mensaje "Reserva confirmada: ANA-1"
