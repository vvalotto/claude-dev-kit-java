Feature: Filtrar y convertir archivos CSV (US-001)
  Como analista de datos
  Quiero filtrar y convertir archivos CSV desde la línea de comandos
  Para automatizar el procesamiento de datos

  Background:
    Given un archivo "socios.csv" con:
      """
      nombre,ciudad,nota
      Ana,Paraná,"dijo ""hola"""
      Luis,Santa Fe,"alto, zurdo"
      Marta,Paraná,
      """

  Scenario: AC1 — convierte las filas a JSON
    When ejecuto: convert socios.csv socios.json
    Then termina con código 0
    And la salida contiene "3 filas"
    And el archivo "socios.json" contiene:
      """
      [
        {"nombre": "Ana", "ciudad": "Paraná", "nota": "dijo \"hola\""},
        {"nombre": "Luis", "ciudad": "Santa Fe", "nota": "alto, zurdo"},
        {"nombre": "Marta", "ciudad": "Paraná", "nota": ""}
      ]
      """

  Scenario: AC2 — muestra solo las filas que coinciden
    When ejecuto: filter socios.csv ciudad Paraná
    Then termina con código 0
    And la salida es:
      """
      nombre,ciudad,nota
      Ana,Paraná,"dijo ""hola"""
      Marta,Paraná,
      """

  Scenario: AC2 — sin coincidencias muestra solo el encabezado
    When ejecuto: filter socios.csv ciudad paraná
    Then termina con código 0
    And la salida es:
      """
      nombre,ciudad,nota
      """

  Scenario: AC3 — conserva las comas y comillas de los valores
    When ejecuto: filter socios.csv nombre Luis
    Then termina con código 0
    And la salida es:
      """
      nombre,ciudad,nota
      Luis,Santa Fe,"alto, zurdo"
      """

  Scenario: AC4 — el archivo no existe
    When ejecuto: convert falta.csv salida.json
    Then termina con código 1
    And el error contiene "falta.csv"

  Scenario: AC5 — la columna no existe
    When ejecuto: filter socios.csv edad 30
    Then termina con código 1
    And el error contiene "nombre, ciudad, nota"

  Scenario Outline: AC6 — muestra la ayuda
    When ejecuto: <comando>
    Then termina con código <codigo>
    And se muestran los comandos "convert" y "filter"

    Examples:
      | comando  | codigo |
      | --help   | 0      |
      |          | 1      |
      | convertt | 1      |
