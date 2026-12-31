Feature: Alta y baja de suscripciones (US-001)
  Como administrador del servicio
  Quiero dar de alta y de baja suscripciones
  Para controlar quién accede y con qué plan

  Background:
    Given un servicio sin suscripciones

  Scenario Outline: AC1 — da de alta una suscripción
    When doy de alta a "ana@mail.com" con el plan "<plan>"
    Then la acepta y dice que avisó
    And la suscripción de "ana@mail.com" tiene un número, el plan "<plan>" y está "activa" desde hoy
    And "ana@mail.com" recibió 1 aviso

    Examples:
      | plan    |
      | basico  |
      | premium |

  Scenario Outline: AC2 — rechaza otra activa con el mismo email
    Given que "ana@mail.com" tiene una suscripción activa
    When doy de alta a "<email>" con el plan "premium"
    Then la rechaza con "ana@mail.com ya tiene una suscripción activa"

    Examples:
      | email        |
      | ana@mail.com |
      | ANA@Mail.com |

  Scenario: AC2 — acepta un alta después de cancelar la anterior
    Given que "ana@mail.com" tiene una suscripción cancelada
    When doy de alta a "ana@mail.com" con el plan "premium"
    Then la acepta y dice que avisó

  Scenario: AC2 — de varias altas a la vez acepta una sola
    When 8 personas dan de alta a "ana@mail.com" a la vez
    Then se acepta 1 y se rechazan 7 con "ana@mail.com ya tiene una suscripción activa"
    And "ana@mail.com" recibió 1 aviso

  Scenario Outline: AC3 — rechaza un dato que no es válido
    When doy de alta a "<email>" con el plan "<plan>"
    Then la rechaza con "<error>"
    And no se envió ningún aviso

    Examples:
      | email        | plan   | error                                         |
      | ana          | basico | email: debe tener la forma usuario@dominio    |
      |              | basico | email: debe tener la forma usuario@dominio    |
      | ana@mail.com | oro    | plan: debe ser basico o premium               |

  Scenario: AC4 — cancela una suscripción activa
    Given que "ana@mail.com" tiene una suscripción activa
    When cancelo esa suscripción
    Then la acepta y dice que avisó
    And la suscripción está "cancelada" desde hoy
    And "ana@mail.com" recibió 2 avisos

  Scenario: AC5 — rechaza cancelar una que no existe
    When cancelo la suscripción 999999
    Then no la encuentra y responde "No existe la suscripción 999999"

  Scenario: AC5 — rechaza cancelar una ya cancelada
    Given que "ana@mail.com" tiene una suscripción cancelada
    When cancelo esa suscripción
    Then la rechaza diciendo que ya estaba cancelada
    And "ana@mail.com" recibió 2 avisos

  Scenario: AC5 — de varias cancelaciones a la vez acepta una sola
    Given que "ana@mail.com" tiene una suscripción activa
    When 8 personas cancelan esa suscripción a la vez
    Then se acepta 1 y se rechazan 7 diciendo que ya estaba cancelada
    And "ana@mail.com" recibió 2 avisos

  Scenario: AC6 — la suscripción sigue después de reiniciar
    Given que "ana@mail.com" tiene una suscripción activa
    When apago y vuelvo a encender el servicio
    And consulto esa suscripción
    Then la suscripción de "ana@mail.com" tiene un número, el plan "basico" y está "activa" desde hoy

  Scenario: AC6 — informa que la suscripción no existe
    When consulto la suscripción 999999
    Then no la encuentra y responde "No existe la suscripción 999999"

  Scenario: AC7 — el alta queda hecha aunque falle el aviso
    Given que no se pueden enviar avisos
    When doy de alta a "ana@mail.com" con el plan "basico"
    Then la acepta y dice que no avisó
    And la suscripción de "ana@mail.com" tiene un número, el plan "basico" y está "activa" desde hoy

  Scenario: AC7 — la baja queda hecha aunque falle el aviso
    Given que "ana@mail.com" tiene una suscripción activa
    And que no se pueden enviar avisos
    When cancelo esa suscripción
    Then la acepta y dice que no avisó
    And la suscripción está "cancelada" desde hoy
