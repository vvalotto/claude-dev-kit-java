Feature: Ver en la lista quién reservó y con qué código (US-002)
  Como socio del club
  Quiero ver en la lista de horarios el código y el nombre de cada reserva
  Para encontrar la mía sin haber anotado el número

  Background:
    Given un club con cancha-1 y cancha-2, abierto de 8 a 12, sin reservas
    And que son las "09:30" del "2027-03-15"

  Scenario: AC1 — cada hora ocupada muestra el código y el nombre
    Given que "Ana Paz" reservó "cancha-1" el "2027-03-16" de "08:00" a "09:00"
    And que "Beto" reservó "cancha-1" el "2027-03-16" de "10:00" a "11:00"
    When elijo "cancha-1" y el día "2027-03-16"
    Then cada hora muestra sus reservas:
      | hora          | estado  | reservas      |
      | 08:00 a 09:00 | Ocupado | ANA-1 Ana Paz |
      | 09:00 a 10:00 | Libre   |               |
      | 10:00 a 11:00 | Ocupado | BETO-1 Beto   |
      | 11:00 a 12:00 | Libre   |               |

  Scenario: AC2 — una reserva de varias horas aparece en cada una
    Given que "Ana Paz" reservó "cancha-1" el "2027-03-16" de "08:00" a "11:00"
    When elijo "cancha-1" y el día "2027-03-16"
    Then cada hora muestra sus reservas:
      | hora          | estado  | reservas      |
      | 08:00 a 09:00 | Ocupado | ANA-1 Ana Paz |
      | 09:00 a 10:00 | Ocupado | ANA-1 Ana Paz |
      | 10:00 a 11:00 | Ocupado | ANA-1 Ana Paz |
      | 11:00 a 12:00 | Libre   |               |

  Scenario: AC2 — una hora con dos reservas muestra las dos
    Given que "Ana Paz" reservó "cancha-1" el "2027-03-16" de "09:00" a "09:30"
    And que "Beto" reservó "cancha-1" el "2027-03-16" de "09:30" a "10:00"
    When elijo "cancha-1" y el día "2027-03-16"
    Then cada hora muestra sus reservas:
      | hora          | estado  | reservas                   |
      | 08:00 a 09:00 | Libre   |                            |
      | 09:00 a 10:00 | Ocupado | ANA-1 Ana Paz, BETO-1 Beto |
      | 10:00 a 11:00 | Libre   |                            |
      | 11:00 a 12:00 | Libre   |                            |

  Scenario: AC3 — el código lleva a la página de esa reserva
    Given que "Ana Paz" reservó "cancha-1" el "2027-03-16" de "08:00" a "09:00"
    And que "Beto" reservó "cancha-1" el "2027-03-16" de "10:00" a "11:00"
    When elijo "cancha-1" y el día "2027-03-16"
    And toco el código "BETO-1"
    Then veo la reserva "cancha-1, 2027-03-16, 10:00 a 11:00, a nombre de Beto" con su número

  Scenario: AC4 — una hora que ya pasó también muestra su reserva
    Given que "Ana Paz" reservó "cancha-1" el "2027-03-15" de "09:30" a "10:00"
    When elijo "cancha-1" y el día "2027-03-15"
    Then cada hora muestra sus reservas:
      | hora          | estado  | reservas      |
      | 08:00 a 09:00 | Ya pasó |               |
      | 09:00 a 10:00 | Ya pasó | ANA-1 Ana Paz |
      | 10:00 a 11:00 | Libre   |               |
      | 11:00 a 12:00 | Libre   |               |

  Scenario: AC5 — muestra como texto un nombre que contiene HTML
    Given que "Eva <b>Paz</b>" reservó "cancha-1" el "2027-03-16" de "08:00" a "09:00"
    When elijo "cancha-1" y el día "2027-03-16"
    Then cada hora muestra sus reservas:
      | hora          | estado  | reservas             |
      | 08:00 a 09:00 | Ocupado | EVA-1 Eva <b>Paz</b> |
      | 09:00 a 10:00 | Libre   |                      |
      | 10:00 a 11:00 | Libre   |                      |
      | 11:00 a 12:00 | Libre   |                      |
