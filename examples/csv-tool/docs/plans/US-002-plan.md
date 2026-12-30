# Plan de Implementación: US-002 - Combinar y resumir archivos CSV

## Información de la Historia

**US:** US-002
**Título:** Combinar y resumir archivos CSV
**Prioridad:** media
**Puntos:** 5
**Perfil:** generic-java
**Patrón:** generic

## Resumen

**Como** analista de datos
**Quiero** combinar archivos CSV y ver un resumen de su contenido
**Para** revisar los datos antes de procesarlos

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | `merge` combina filas de dos o más archivos, en orden, e informa cuántas son | T2, T4 |
| AC2 | `merge` con encabezados distintos: error con el primer archivo distinto, sin escribir salida, código 1 | T2, T4 |
| AC3 | `stats` muestra cantidad de filas, columnas y valores vacíos | T1, T3, T4 |
| AC4 | `stats` muestra promedio, mínimo y máximo de cada columna numérica, con dos decimales | T1, T3, T4 |
| AC5 | `--help` incluye `merge` y `stats` | T4 |

## Tareas

- [x] T1 — Resumen (record)
  - `src/main/java/csvtool/Resumen.java`: cantidad de filas, columnas, valores vacíos y estadísticas de las columnas numéricas de una tabla
  - Contrato:
    - `record Resumen(int filas, int columnas, int vacios, List<ColumnaNumerica> numericas)`
    - `record Resumen.ColumnaNumerica(String nombre, double promedio, double minimo, double maximo)` — anidado en `Resumen`, sin lógica propia
    - `static Resumen Resumen.de(Tabla tabla)` — calcula el resumen de `tabla`; una columna es numérica si tiene al menos un valor no vacío y todos sus valores no vacíos son números, y entra en `numericas` en el orden de las columnas de `tabla` — ninguna excepción
  - Cubre: AC3, AC4
- [x] T2 — Combinador (clase con lógica)
  - `src/main/java/csvtool/Combinador.java`: combina en una sola tabla las filas de varias tablas nombradas, en el orden dado
  - Contrato:
    - `static Tabla Combinador.combinar(List<String> nombres, List<Tabla> tablas)` — combina las filas de `tablas` en el orden dado, con las columnas de la primera — lanza `ErrorCsv` que nombra el primer elemento de `nombres` cuya tabla tiene columnas distintas a las de la primera
  - Cubre: AC1, AC2
- [x] T3 — FormatoResumen (clase con lógica)
  - `src/main/java/csvtool/FormatoResumen.java`: convierte un `Resumen` en el texto que ve el usuario
  - Contrato:
    - `static String FormatoResumen.escribir(Resumen resumen)` — da el texto con la cantidad de filas, columnas y valores vacíos, y una línea por cada columna numérica con su promedio, mínimo y máximo redondeados a dos decimales — ninguna excepción
  - Cubre: AC3, AC4
- [x] T4 — Integración: CsvTool
  - `src/main/java/csvtool/CsvTool.java`: agrega los comandos `merge` y `stats`, y los incluye en la ayuda
  - Contrato: ninguno — conecta `Combinador`, `Resumen` y `FormatoResumen` con `Archivos` y `FormatoCsv` ya existentes, y actualiza el texto de ayuda (`AYUDA`)
  - Cubre: AC1, AC2, AC3, AC4, AC5

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `Tabla` (`src/main/java/csvtool/Tabla.java`) | sí | reutilizar — ni `Combinador` ni `Resumen` la modifican |
| `ErrorCsv` (`src/main/java/csvtool/ErrorCsv.java`) | sí | reutilizar |
| `Archivos` (`src/main/java/csvtool/Archivos.java`) | sí | reutilizar |
| `FormatoCsv` (`src/main/java/csvtool/FormatoCsv.java`) | sí | reutilizar — lee cada CSV de entrada antes de combinar o resumir |
| `CsvTool` (`src/main/java/csvtool/CsvTool.java`) | sí | modificar (T4) |
| `Resumen` (`src/main/java/csvtool/Resumen.java`) | no | crear (T1) |
| `Combinador` (`src/main/java/csvtool/Combinador.java`) | no | crear (T2) |
| `FormatoResumen` (`src/main/java/csvtool/FormatoResumen.java`) | no | crear (T3) |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** ninguna
