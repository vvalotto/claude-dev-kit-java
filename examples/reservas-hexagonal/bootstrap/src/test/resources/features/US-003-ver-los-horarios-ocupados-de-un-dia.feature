Feature: Ver los horarios ocupados de un día (US-003)
  Como socio de un club
  Quiero ver qué horarios ya están ocupados
  Para elegir uno libre antes de reservar

  Background:
    Given que ahora es "2027-03-10T09:30"

  Scenario: AC1 — muestra los horarios ocupados, en orden
    Given que "cancha-1" está reservada el "2027-03-15" de "18:00" a "19:30"
    And que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    And que "cancha-2" está reservada el "2027-03-15" de "12:00" a "13:00"
    And que "cancha-1" está reservada el "2027-03-16" de "14:00" a "15:00"
    When consulto la agenda de "cancha-1" del "2027-03-15"
    Then se muestra "cancha-1, 2027-03-15, ocupado: 10:00 a 11:00 (ANA-2, Ana), 18:00 a 19:30 (ANA-1, Ana)"

  Scenario: AC2 — avisa que no hay reservas
    When consulto la agenda de "cancha-1" del "2027-03-15"
    Then se muestra "cancha-1, 2027-03-15, sin reservas"

  Scenario Outline: AC3 — rechaza un dato inválido
    When consulto la agenda de "<recurso>" del "<fecha>"
    Then se rechaza con un error que nombra "<dato>"

    Examples:
      | recurso  | fecha      | dato       |
      | cancha-1 | 15/03/2027 | 15/03/2027 |
      |          | 2027-03-15 | recurso    |

  Scenario: AC4 — varias personas piden el mismo horario a la vez
    When 8 personas reservan a la vez "cancha-1" el "2027-03-15" de "10:00" a "11:00"
    Then se confirma 1 y se rechazan 7 con un error que nombra "cancha-1"

  Scenario: AC4 — varias personas piden horarios distintos a la vez
    When 8 personas reservan a la vez una hora distinta de "cancha-1" el "2027-03-15"
    Then se confirman todas y ninguna se pierde
