Feature: Reservar un recurso (US-001)
  Como socio de un club
  Quiero reservar un recurso, como una cancha, para un día y un horario
  Para usarlo sin superponerme con otra persona

  Background:
    Given que ahora es "2027-03-10T09:30"

  Scenario: AC1 — confirma la reserva y muestra su número
    When reservo "cancha-1" el "2027-03-15" de "10:00" a "11:00" a nombre de "Ana"
    Then la reserva queda confirmada con un número

  Scenario Outline: AC2 — rechaza una reserva que se superpone
    Given que "cancha-1" está reservada el "2027-03-15" de "10:00" a "12:00"
    When reservo "cancha-1" el "2027-03-15" de "<desde>" a "<hasta>" a nombre de "Bruno"
    Then se rechaza con un error que nombra "10:00 a 12:00"

    Examples:
      | desde | hasta |
      | 11:00 | 13:00 |
      | 10:30 | 11:30 |
      | 09:00 | 13:00 |

  Scenario Outline: AC2 — acepta una reserva que no se superpone
    Given que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    When reservo "<recurso>" el "<fecha>" de "<desde>" a "<hasta>" a nombre de "Bruno"
    Then la reserva queda confirmada con un número

    Examples:
      | recurso  | fecha      | desde | hasta |
      | cancha-1 | 2027-03-15 | 11:00 | 12:00 |
      | cancha-1 | 2027-03-16 | 10:00 | 11:00 |
      | cancha-2 | 2027-03-15 | 10:00 | 11:00 |

  Scenario Outline: AC3 — rechaza una reserva que empieza en el pasado
    When reservo "cancha-1" el "<fecha>" de "<desde>" a "23:00" a nombre de "Ana"
    Then se rechaza con un error que nombra "ya pasó"

    Examples:
      | fecha      | desde |
      | 2027-03-09 | 10:00 |
      | 2027-03-10 | 09:00 |

  Scenario: AC4 — muestra una reserva hecha en otra ejecución
    Given que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    When consulto esa reserva
    Then se muestran "cancha-1", "2027-03-15", "10:00 a 11:00" y el nombre de quien reservó

  Scenario: AC5 — informa que la reserva no existe
    When consulto la reserva "no-existe"
    Then se rechaza con un error que nombra "no-existe"

  Scenario Outline: AC6 — rechaza un dato inválido y lo nombra
    When reservo "<recurso>" el "<fecha>" de "<desde>" a "<hasta>" a nombre de "<nombre>"
    Then se rechaza con un error que nombra "<dato>"

    Examples:
      | recurso  | fecha      | desde | hasta | nombre | dato       |
      | cancha-1 | 15/03/2027 | 10:00 | 11:00 | Ana    | 15/03/2027 |
      | cancha-1 | 2027-02-30 | 10:00 | 11:00 | Ana    | 2027-02-30 |
      | cancha-1 | 2027-03-15 | 10    | 11:00 | Ana    | 10         |
      | cancha-1 | 2027-03-15 | 10:00 | 25:00 | Ana    | 25:00      |
      | cancha-1 | 2027-03-15 | 11:00 | 11:00 | Ana    | horario    |
      |          | 2027-03-15 | 10:00 | 11:00 | Ana    | recurso    |
      | cancha-1 | 2027-03-15 | 10:00 | 11:00 |        | nombre     |
