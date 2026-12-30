Feature: Ordenar filas y elegir columnas (US-003)
  Como analista de datos
  Quiero ordenar las filas de un archivo CSV y quedarme con algunas columnas
  Para preparar los datos que voy a compartir

  Scenario: AC1 — ordena las filas de menor a mayor
    Given un archivo "entrada.csv" con:
      """
      nombre,ciudad
      Marta,Rosario
      Ana,Paraná
      Luis,Córdoba
      """
    When ejecuto: sort entrada.csv nombre
    Then termina con código 0
    And la salida es:
      """
      nombre,ciudad
      Ana,Paraná
      Luis,Córdoba
      Marta,Rosario
      """

  Scenario: AC1 — las filas con el mismo valor conservan el orden original
    Given un archivo "entrada.csv" con:
      """
      nombre,ciudad
      Marta,Rosario
      Pedro,Paraná
      Luis,Rosario
      Ana,Paraná
      """
    When ejecuto: sort entrada.csv ciudad
    Then termina con código 0
    And la salida es:
      """
      nombre,ciudad
      Pedro,Paraná
      Ana,Paraná
      Marta,Rosario
      Luis,Rosario
      """

  Scenario: AC2 — una columna numérica se ordena por número
    Given un archivo "entrada.csv" con:
      """
      nombre,puntaje
      Ana,10
      Luis,9
      Marta,9.5
      """
    When ejecuto: sort entrada.csv puntaje
    Then termina con código 0
    And la salida es:
      """
      nombre,puntaje
      Luis,9
      Marta,9.5
      Ana,10
      """

  Scenario: AC2 — una columna con números y textos se ordena como texto
    Given un archivo "entrada.csv" con:
      """
      nombre,codigo
      Ana,9
      Luis,A1
      Marta,10
      """
    When ejecuto: sort entrada.csv codigo
    Then termina con código 0
    And la salida es:
      """
      nombre,codigo
      Marta,10
      Ana,9
      Luis,A1
      """

  Scenario: AC2 — los valores vacíos van al final en una columna numérica
    Given un archivo "entrada.csv" con:
      """
      nombre,puntaje
      Ana,
      Luis,10
      Marta,
      Pedro,9
      """
    When ejecuto: sort entrada.csv puntaje
    Then termina con código 0
    And la salida es:
      """
      nombre,puntaje
      Pedro,9
      Luis,10
      Ana,
      Marta,
      """

  Scenario: AC2 — los valores vacíos van al final en una columna de texto
    Given un archivo "entrada.csv" con:
      """
      nombre,ciudad
      Ana,
      Luis,Rosario
      Marta,Paraná
      """
    When ejecuto: sort entrada.csv ciudad
    Then termina con código 0
    And la salida es:
      """
      nombre,ciudad
      Marta,Paraná
      Luis,Rosario
      Ana,
      """

  Scenario: AC3 — muestra las columnas en el orden en que se piden
    Given un archivo "entrada.csv" con:
      """
      nombre,edad,ciudad
      Ana,30,Paraná
      Luis,25,Rosario
      """
    When ejecuto: select entrada.csv ciudad nombre
    Then termina con código 0
    And la salida es:
      """
      ciudad,nombre
      Paraná,Ana
      Rosario,Luis
      """

  Scenario: AC3 — muestra una sola columna
    Given un archivo "entrada.csv" con:
      """
      nombre,edad,ciudad
      Ana,30,Paraná
      Luis,25,Rosario
      """
    When ejecuto: select entrada.csv edad
    Then termina con código 0
    And la salida es:
      """
      edad
      30
      25
      """

  Scenario: AC4 — ordenar por una columna que no existe
    Given un archivo "entrada.csv" con:
      """
      nombre,edad
      Ana,30
      """
    When ejecuto: sort entrada.csv altura
    Then termina con código 1
    And el error contiene "altura"

  Scenario: AC4 — elegir una columna que no existe
    Given un archivo "entrada.csv" con:
      """
      nombre,edad
      Ana,30
      """
    When ejecuto: select entrada.csv nombre altura
    Then termina con código 1
    And el error contiene "altura"

  Scenario: AC5 — la ayuda incluye los comandos nuevos
    Given un directorio de trabajo vacío
    When ejecuto: --help
    Then termina con código 0
    And se muestran los comandos "sort" y "select"
