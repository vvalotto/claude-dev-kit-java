# Diseño de tests — US-003

## T1 — Columna

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `Columna(nombre, valores)` | copia la lista: cambiar la original no la afecta | n/a — sin dominio ordenado | — |
| `esNumerica()` | todos números (enteros, decimales, negativos); números y vacíos; todos textos; números y textos mezclados; todos vacíos; textos que Java lee como números (`NaN`, `10d`, `0x1p3`) y números fuera de rango, agregados después del cierre | 0 valores; 1 valor numérico; 1 valor vacío | — |

### Caja blanca

Sin casos nuevos: los de caja negra ejercen los dos operandos del `&&` de `esNumerica`, los dos retornos de `esNumero` y su `catch`.

## T2 — Resumen

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `Resumen.de(tabla)` | sin casos nuevos — el contrato no cambia; lo cubren los de T1 en `US-002-test-design.md`, que corren sin modificar | ídem | — |

### Caja blanca

Sin casos nuevos: `ResumenTest` ejerce las dos ramas de `if (columna.esNumerica())` y el ciclo con una y varias columnas.

## T3 — Tabla

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `ordenar(columna)` | columna de texto; numérica (enteros, decimales, negativos); números y textos mezclados (compara textos); empates (texto igual, y números iguales escritos distinto, como `9` y `9.0`); vacíos en numérica y en texto (al final, en su orden original); columna que no es la primera; columna inexistente | 0 filas; 1 fila; todos los valores vacíos | — |
| `elegir(nombres)` | algunas columnas en otro orden; todas; un nombre inexistente; varios inexistentes (nombra el primero); un nombre repetido (se muestra dos veces) | 1 nombre; 0 filas. 0 nombres: fuera del contrato (precondición) | — |

### Caja blanca

Sin casos nuevos: los de caja negra ejercen las dos ramas de la elección del comparador, los filtros de filas con y sin valor, y las dos ramas de `posicionDe`.

## T4 — Integración: CsvTool

Se prueba en la Fase 5: es el punto de entrada, sin contrato propio. También lo recorren los escenarios de la Fase 6.

## Integración

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Tabla.java` | `sort` y `select` muestran la tabla ordenada o recortada, en `CsvToolTablaIT` | columna inexistente: `ErrorCsv` la nombra, código 1, sin salida; sin columna: ayuda y código 1 | salida y errores | AC1, AC2, AC3, AC4 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Archivos.java` | lee la entrada; la recorre `CsvToolTablaIT` | no existe, no se puede leer: `CsvToolArchivosIT` (US-001) | salida y errores | AC1, AC3 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/FormatoCsv.java` | lee y escribe valores con comas, en `CsvToolTablaIT` | archivo con una fila incompleta: `CsvToolFormatoCsvIT` (US-001) | salida y errores | AC1, AC3 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Resumen.java` | `stats` da el mismo resultado con la regla de `Columna`, en `CsvToolResumenIT` (US-002), sin modificar | tabla sin filas (US-002) | salida y errores | AC2 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Combinador.java` | n/a — sin cambios en esta US; la recorre `CsvToolCombinadorIT` (US-002) | n/a | — | — |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/FormatoJson.java` | n/a — sin cambios en esta US; la recorre `CsvToolArchivosIT` (US-001) | n/a | — | — |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/FormatoResumen.java` | n/a — sin cambios en esta US; la recorre `CsvToolResumenIT` (US-002) | n/a | — | — |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/ErrorCsv.java` | n/a — excepción; la recorre `CsvToolTablaIT` | n/a | — | AC4 |
| `src/main/java/csvtool/Resumen.java` → `src/main/java/csvtool/Columna.java` | n/a — `ResumenTest` ya usa `Columna` real | n/a | — | AC2 |
| `src/main/java/csvtool/Resumen.java` → `src/main/java/csvtool/Tabla.java` | n/a — `ResumenTest` ya usa `Tabla` real | n/a | — | AC2 |
| `src/main/java/csvtool/Tabla.java` → `src/main/java/csvtool/Columna.java` | n/a — `TablaTest` ya usa `Columna` real | n/a | — | AC2 |
| `src/main/java/csvtool/Tabla.java` → `src/main/java/csvtool/ErrorCsv.java` | n/a — excepción; `TablaTest` ya la recorre | n/a | — | AC4 |
