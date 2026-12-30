# Diseño de tests — US-002

## T1 — Resumen

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `Resumen.de(tabla)` | columna numérica sin valores vacíos; columna numérica con algún valor vacío; columna totalmente vacía (no numérica); columna de texto (no numérica); columna con texto y números mezclados (no numérica) | tabla sin filas (0 filas) | — |
| `ColumnaNumerica(nombre, promedio, minimo, maximo)` | trivial — record sin validaciones | n/a | — |

## T2 — Combinador

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `combinar(nombres, tablas)` | todas con las mismas columnas; una tabla intermedia con columnas distintas de la primera (reporta el primer archivo distinto, no el que realmente difiere entre sí) | lista con una sola tabla | — |

## T3 — FormatoResumen

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `escribir(resumen)` | sin columnas numéricas; una columna numérica; varias columnas numéricas (conserva el orden); valores que requieren redondeo a dos decimales | resumen con 0 filas y 0 vacíos | — |

## T4 — Integración: CsvTool

Contrato: ninguno. Punto de entrada: se prueba en la Fase 5 (integración) y con los escenarios de la Fase 6.

## Integración

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Combinador.java` | combina y escribe la salida, con el conteo de filas, en `CsvToolCombinadorIT` | encabezados distintos: `ErrorCsv` nombra el archivo, código 1, no escribe la salida | salida y errores | AC1, AC2 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Resumen.java` | calcula el resumen de la tabla leída, en `CsvToolResumenIT` | tabla sin filas: resumen vacío, sin columnas numéricas | salida y errores | AC3, AC4 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/FormatoResumen.java` | imprime el resumen formateado, en `CsvToolResumenIT` | tabla sin filas: solo cabecera (filas/columnas/vacíos), sin líneas de columnas numéricas | salida y errores | AC3, AC4 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Archivos.java` | lee los archivos de `merge` y `stats`, en `CsvToolArchivosIT` (US-001) | no existe, no se puede leer | salida y errores | AC1, AC2, AC3, AC4 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/FormatoCsv.java` | interpreta los CSV de entrada de `merge` y `stats`, en `CsvToolFormatoCsvIT` (US-001) | archivo con una fila incompleta | salida y errores | AC1, AC2, AC3, AC4 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/FormatoJson.java` | n/a — sin cambios en esta US; la recorre `CsvToolArchivosIT` (US-001) | n/a | — | — |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Tabla.java` | n/a — `Tabla` es un record sin recursos externos; la recorren todos los IT de `CsvTool` | n/a | — | AC1, AC2, AC3, AC4 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/ErrorCsv.java` | n/a — excepción; la recorren las filas de arriba | n/a | — | AC2 |
| `src/main/java/csvtool/Combinador.java` → `src/main/java/csvtool/Tabla.java` | n/a — `Tabla` es un record sin recursos externos; `CombinadorTest` ya la usa real | n/a | — | AC1, AC2 |
| `src/main/java/csvtool/Combinador.java` → `src/main/java/csvtool/ErrorCsv.java` | n/a — excepción; `CombinadorTest` ya la recorre | n/a | — | AC2 |
| `src/main/java/csvtool/FormatoResumen.java` → `src/main/java/csvtool/Resumen.java` | n/a — `Resumen` es un record sin recursos externos; `FormatoResumenTest` ya lo usa real | n/a | — | AC3, AC4 |
| `src/main/java/csvtool/Resumen.java` → `src/main/java/csvtool/Tabla.java` | n/a — `Tabla` es un record sin recursos externos; `ResumenTest` ya la usa real | n/a | — | AC3, AC4 |
