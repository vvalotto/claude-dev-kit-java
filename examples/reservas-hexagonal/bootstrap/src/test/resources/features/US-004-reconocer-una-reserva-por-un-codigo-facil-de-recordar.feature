Feature: Reconocer una reserva por un código fácil de recordar (US-004)
  Como socio de un club
  Quiero que mi reserva tenga un código corto y verla en la agenda con mi nombre
  Para encontrarla sin haber anotado un número largo

  Background:
    Given que ahora es "2027-03-10T09:30"

  Scenario Outline: AC1 — el código lleva el primer nombre
    When reservo "cancha-1" el "2027-03-15" de "10:00" a "11:00" a nombre de "<nombre>"
    Then se muestra "Reserva confirmada: <codigo>"

    Examples:
      | nombre           | codigo    |
      | Victor           | VICTOR-1  |
      | María José Pérez | MARIA-1   |
      | Íñigo            | INIGO-1   |
      | 李雷              | RESERVA-1 |

  Scenario: AC1 — la reserva siguiente suma uno, en cualquier recurso y día
    Given que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    When reservo "cancha-2" el "2027-03-16" de "18:00" a "19:00" a nombre de "Ana"
    Then se muestra "Reserva confirmada: ANA-2"

  Scenario: AC1 — una reserva rechazada no gasta número
    Given que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    When reservo "cancha-1" el "2027-03-15" de "10:30" a "11:30" a nombre de "Ana"
    And reservo "cancha-1" el "2027-03-15" de "11:00" a "12:00" a nombre de "Ana"
    Then se muestra "Reserva confirmada: ANA-2"

  Scenario Outline: AC2 — encuentra la reserva aunque se escriba distinto
    Given que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    When consulto la reserva "<escrito>"
    Then se muestra "cancha-1, 2027-03-15, 10:00 a 11:00, a nombre de Ana"

    Examples:
      | escrito |
      | ana-1   |
      | ANA-1   |

  Scenario: AC3 — la agenda muestra el código y el nombre
    Given que "cancha-1" está reservada el "2027-03-15" de "18:00" a "19:30"
    And que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    When consulto la agenda de "cancha-1" del "2027-03-15"
    Then se muestra "cancha-1, 2027-03-15, ocupado: 10:00 a 11:00 (ANA-2, Ana), 18:00 a 19:30 (ANA-1, Ana)"

  Scenario: AC4 — con el archivo, dos personas con el mismo nombre no comparten código
    When 8 personas reservan a la vez una hora distinta de "cancha-1" el "2027-03-15"
    Then se confirman todas y ninguna se pierde
    And sus códigos van de "ANA-1" a "ANA-8"

  Scenario: AC4 — con la base de datos, dos personas con el mismo nombre no comparten código
    Given una base de datos vacía
    When 8 personas reservan a la vez una hora distinta de "cancha-1" el "2027-03-15"
    Then se confirman todas y ninguna se pierde
    And sus códigos van de "ANA-1" a "ANA-8"

  Scenario: AC5 — encuentra una reserva con el número largo de antes
    Given una reserva anterior con el número "34c8188d-15d6-4237-bf01-ae33c7d3ff63"
    When consulto la reserva "34c8188d-15d6-4237-bf01-ae33c7d3ff63"
    Then se muestra "cancha-1, 2027-03-15, 10:00 a 11:00, a nombre de Ana"
