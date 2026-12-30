Feature: Combinar y resumir archivos CSV (US-002)
  Como analista de datos
  Quiero combinar archivos CSV y ver un resumen de su contenido
  Para revisar los datos antes de procesarlos

  Scenario: AC1 — combina dos archivos en el orden indicado
    Given un archivo "a.csv" con:
      """
      nombre,edad
      Ana,30
      Luis,25
      """
    And un archivo "b.csv" con:
      """
      nombre,edad
      Marta,40
      """
    When ejecuto: merge a.csv b.csv salida.csv
    Then termina con código 0
    And la salida contiene "3 filas"
    And el archivo "salida.csv" contiene:
      """
      nombre,edad
      Ana,30
      Luis,25
      Marta,40
      """

  Scenario: AC1 — combina más de dos archivos
    Given un archivo "a.csv" con:
      """
      nombre,edad
      Ana,30
      Luis,25
      """
    And un archivo "b.csv" con:
      """
      nombre,edad
      Marta,40
      """
    And un archivo "c.csv" con:
      """
      nombre,edad
      Pedro,22
      """
    When ejecuto: merge a.csv b.csv c.csv salida.csv
    Then termina con código 0
    And la salida contiene "4 filas"
    And el archivo "salida.csv" contiene:
      """
      nombre,edad
      Ana,30
      Luis,25
      Marta,40
      Pedro,22
      """

  Scenario: AC2 — los encabezados no son iguales
    Given un archivo "a.csv" con:
      """
      nombre,edad
      Ana,30
      """
    And un archivo "d.csv" con:
      """
      nombre,ciudad
      Juana,Rosario
      """
    When ejecuto: merge a.csv d.csv salida.csv
    Then termina con código 1
    And el error contiene "d.csv"
    And no existe el archivo "salida.csv"

  Scenario: AC3 — muestra la cantidad de filas, columnas y valores vacíos
    Given un archivo "entrada.csv" con:
      """
      nombre,edad,puntaje
      Ana,30,
      Luis,25,8.5
      Marta,,9
      """
    When ejecuto: stats entrada.csv
    Then termina con código 0
    And la salida contiene "filas: 3"
    And la salida contiene "columnas: 3"
    And la salida contiene "vacíos: 2"

  Scenario: AC4 — calcula promedio, mínimo y máximo de las columnas numéricas
    Given un archivo "entrada.csv" con:
      """
      nombre,edad,puntaje
      Ana,30,
      Luis,25,8.5
      Marta,,9
      """
    When ejecuto: stats entrada.csv
    Then termina con código 0
    And la salida contiene "edad: promedio 27.50, mínimo 25.00, máximo 30.00"
    And la salida contiene "puntaje: promedio 8.75, mínimo 8.50, máximo 9.00"

  Scenario: AC4 — una columna sin ningún valor no es numérica
    Given un archivo "vacia.csv" con:
      """
      nombre,telefono
      Ana,
      Luis,
      """
    When ejecuto: stats vacia.csv
    Then termina con código 0
    And la salida contiene "vacíos: 2"
    And la salida no contiene "telefono:"

  Scenario: AC5 — la ayuda incluye los comandos nuevos
    Given un directorio de trabajo vacío
    When ejecuto: --help
    Then termina con código 0
    And se muestran los comandos "merge" y "stats"
