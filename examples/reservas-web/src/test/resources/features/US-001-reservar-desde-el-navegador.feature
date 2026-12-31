Feature: Reservar desde el navegador (US-001)
  Como socio del club
  Quiero ver los horarios y reservar una cancha desde el navegador
  Para no tener que llamar por teléfono ni usar la terminal

  Background:
    Given un club con cancha-1 y cancha-2, abierto de 8 a 12, sin reservas
    And que son las "09:30" del "2027-03-15"

  Scenario: AC1 — muestra la primera cancha y el día de hoy
    When abro la página de inicio
    Then veo los horarios de "cancha-1" del "2027-03-15"
    And las horas se ven así:
      | 08:00 a 09:00 | Ya pasó |
      | 09:00 a 10:00 | Ya pasó |
      | 10:00 a 11:00 | Libre   |
      | 11:00 a 12:00 | Libre   |

  Scenario: AC1 — muestra las horas ocupadas de otra cancha y otro día
    Given que "cancha-2" está reservada el "2027-03-16" de "09:30" a "11:00"
    When elijo "cancha-2" y el día "2027-03-16"
    Then veo los horarios de "cancha-2" del "2027-03-16"
    And las horas se ven así:
      | 08:00 a 09:00 | Libre   |
      | 09:00 a 10:00 | Ocupado |
      | 10:00 a 11:00 | Ocupado |
      | 11:00 a 12:00 | Libre   |

  Scenario: AC2 — reserva una hora libre
    When abro la página de inicio
    And elijo reservar a las "10:00"
    And completo el nombre "Ana Paz" y confirmo
    Then veo la reserva "cancha-1, 2027-03-15, 10:00 a 11:00, a nombre de Ana Paz" con su número
    And a las "10:00" del "2027-03-15" "cancha-1" se ve "Ocupado"

  Scenario: AC3 — muestra el motivo del rechazo y conserva lo escrito
    When abro la página de inicio
    And elijo reservar a las "10:00"
    But otra persona reserva "cancha-1" el "2027-03-15" de "10:00" a "11:00"
    And completo el nombre "Ana Paz" y confirmo
    Then veo el error "cancha-1 ya está reservado el 2027-03-15 de 10:00 a 11:00"
    And el formulario conserva "cancha-1", "2027-03-15", "10:00", "11:00" y "Ana Paz"

  Scenario: AC4 — consulta una reserva por su número
    Given que "cancha-1" está reservada el "2027-03-16" de "08:00" a "09:00"
    When consulto esa reserva por su número
    Then veo la reserva "cancha-1, 2027-03-16, 08:00 a 09:00, a nombre de Beto" con su número

  Scenario: AC4 — informa que el número no existe
    When consulto la reserva "no-existe"
    Then veo el error "No existe la reserva no-existe"

  Scenario Outline: AC5 — rechaza un dato inválido
    When abro la dirección "<direccion>"
    Then veo el error "<motivo>"

    Examples:
      | direccion                              | motivo                                                     |
      | /?recurso=cancha-1&fecha=2027-02-30    | La fecha «2027-02-30» no es válida: se escribe como 2027-03-15 |
      | /?recurso=cancha-9&fecha=2027-03-15    | El club no tiene «cancha-9»                                |

  Scenario: AC6 — muestra el HTML como texto
    When abro la página de inicio
    And elijo reservar a las "10:00"
    And completo el nombre "<b>Ana</b>" y confirmo
    Then veo la reserva "cancha-1, 2027-03-15, 10:00 a 11:00, a nombre de <b>Ana</b>" con su número
