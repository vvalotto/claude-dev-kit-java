Feature: Compartir las reservas en una base de datos (US-002)
  Como administrador del club
  Quiero que las reservas estén en una base de datos
  Para que se pueda reservar desde varias computadoras a la vez

  Background:
    Given que ahora es "2027-03-10T09:30"

  Scenario: AC1 — una computadora ve lo que reservó otra
    Given una base de datos vacía
    And que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    When consulto esa reserva desde otra computadora
    Then se muestran "cancha-1", "2027-03-15", "10:00 a 11:00" y el nombre de quien reservó

  Scenario: AC1 — sin base de datos configurada se usa el archivo
    Given que "cancha-1" está reservada el "2027-03-15" de "10:00" a "11:00"
    When consulto esa reserva
    Then se muestran "cancha-1", "2027-03-15", "10:00 a 11:00" y el nombre de quien reservó

  Scenario: AC2 — varias personas piden el mismo horario a la vez
    Given una base de datos vacía
    When 8 personas reservan a la vez "cancha-1" el "2027-03-15" de "10:00" a "11:00"
    Then se confirma 1 y se rechazan 7 con un error que nombra "ya está reservado"

  Scenario: AC3 — la base de datos no responde
    Given una base de datos que no responde, con la contraseña "secreta"
    When reservo "cancha-1" el "2027-03-15" de "10:00" a "11:00" a nombre de "Ana"
    Then se rechaza con un error que nombra "base de datos"
    And el error no muestra "secreta"
