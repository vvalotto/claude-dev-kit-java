Feature: Administrar contactos (US-001)
  Como desarrollador de una aplicación de agenda
  Quiero una API para administrar contactos
  Para guardarlos y consultarlos desde cualquier pantalla

  Background:
    Given una agenda sin contactos

  Scenario: AC1 — crea un contacto
    When creo el contacto "Ana Paz", "ana@mail.com", "343 555 1234"
    Then responde 201
    And la respuesta tiene los datos "Ana Paz", "ana@mail.com", "343 555 1234" y un id

  Scenario: AC2 — muestra todos, ordenados por nombre
    Given que existe el contacto "Zoe Luz", "zoe@mail.com", "1"
    And que existe el contacto "Ana Paz", "ana@mail.com", "2"
    When pido todos los contactos
    Then responde 200
    And los nombres son "Ana Paz, Zoe Luz"

  Scenario: AC2 — muestra uno
    Given que existe el contacto "Ana Paz", "ana@mail.com", "2"
    When pido ese contacto
    Then responde 200
    And la respuesta tiene los datos "Ana Paz", "ana@mail.com", "2" y un id

  Scenario: AC3 — reemplaza los datos
    Given que existe el contacto "Ana Paz", "ana@mail.com", "2"
    When reemplazo ese contacto por "Ana Sol", "sol@mail.com", "3"
    Then responde 200
    And la respuesta tiene los datos "Ana Sol", "sol@mail.com", "3" y un id

  Scenario: AC4 — borra un contacto
    Given que existe el contacto "Ana Paz", "ana@mail.com", "2"
    When borro ese contacto
    Then responde 204
    When pido ese contacto
    Then responde 404

  Scenario Outline: AC5 — informa que el id no existe
    When <operación> el contacto 999
    Then responde 404
    And el error nombra "999"

    Examples:
      | operación |
      | pido      |
      | reemplazo |
      | borro     |

  Scenario Outline: AC6 — rechaza un dato inválido y no guarda
    When creo el contacto "<nombre>", "<email>", "<telefono>"
    Then responde 400
    And el error nombra "<dato>"
    And la agenda sigue vacía

    Examples:
      | nombre | email        | telefono | dato     |
      |        | ana@mail.com | 2        | nombre   |
      | Ana    | ana@mail.com |          | teléfono |
      | Ana    |              | 2        | email    |
      | Ana    | ana.mail.com | 2        | email    |

  Scenario: AC7 — rechaza un email repetido al crear
    Given que existe el contacto "Ana Paz", "ana@mail.com", "2"
    When creo el contacto "Otra Ana", "ANA@mail.com", "3"
    Then responde 409
    And el error nombra "ana@mail.com"

  Scenario: AC7 — rechaza un email repetido al reemplazar
    Given que existe el contacto "Zoe Luz", "zoe@mail.com", "1"
    And que existe el contacto "Ana Paz", "ana@mail.com", "2"
    When reemplazo ese contacto por "Ana Paz", "zoe@mail.com", "2"
    Then responde 409
    And el error nombra "zoe@mail.com"

  Scenario: AC8 — ofrece una página para probar la API
    When abro la página de Swagger
    Then responde 200
    And están descriptas las operaciones "get, post" de "/api/contactos"
    And están descriptas las operaciones "delete, get, put" de "/api/contactos/{id}"
