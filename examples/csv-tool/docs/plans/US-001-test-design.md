# Diseño de tests — US-001

## T1 — ErrorCsv

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| Constructores | trivial — solo pasan los datos a la clase base | n/a | — |

## T2 — Tabla

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `Tabla(columnas, filas)` | todas las filas completas; fila con valores de menos; fila con valores de más | sin filas; la que falla es la última | — |
| `filtrar(columna, valor)` | hay coincidencias; no hay; difiere en mayúsculas; columna inexistente | n/a — textos sin orden | — |

## T3 — FormatoCsv

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `leer(texto)` | valores simples; con coma, comilla o salto de línea entre comillas; valor vacío; línea vacía; fin de línea `\n` y `\r\n`; comilla sin cerrar | texto vacío; solo encabezado; última línea sin salto; valor vacío al final | — |
| `escribir(tabla)` | valor simple; con coma; con comilla; con salto de línea | sin filas | — |

### Caja blanca

| Método | Camino / rama | Entrada que lo ejerce | Resultado esperado | Dobles |
|---|---|---|---|---|
| `leer(texto)` | la comilla es la primera letra del texto | `"a,b"` entre comillas | una columna `a,b` | — |
| `leer(texto)` | línea que solo tiene un valor vacío entre comillas | `a`, `""`, línea vacía, `1` | dos filas: la vacía entre comillas cuenta | — |

## T4 — FormatoJson

| Método | Particiones de equivalencia | Valores límite | Dobles |
|---|---|---|---|
| `escribir(tabla)` | texto simple; comilla; barra invertida; salto de línea y tabulación; otro carácter de control; acentos | sin filas; una fila; dos filas | — |

## T5 — Archivos

Recurso: usa el disco. Se prueba en la sección Integración.

## T6 — CsvTool

Punto de entrada: se prueba en la sección Integración y con los escenarios.

## Integración

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Archivos.java` | lee y guarda en UTF-8 | no existe, no se puede leer, no se puede escribir | salida y errores | AC1, AC4 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/FormatoCsv.java` | filtra y conserva las comillas | archivo con una fila incompleta | salida y errores | AC2, AC3 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/FormatoJson.java` | contenido del JSON, en CsvToolArchivosIT | n/a — no declara errores | salida y errores | AC1 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/Tabla.java` | filtrado, en CsvToolFormatoCsvIT | columna inexistente: escenario AC5 | — | AC2, AC5 |
| `src/main/java/csvtool/CsvTool.java` → `src/main/java/csvtool/ErrorCsv.java` | n/a — excepción; la recorren las dos filas de arriba | n/a | — | AC4 |
| `src/main/java/csvtool/Archivos.java` → `src/main/java/csvtool/ErrorCsv.java` | n/a — excepción; la recorre CsvToolArchivosIT | n/a | — | AC4 |
| `src/main/java/csvtool/FormatoCsv.java` → `src/main/java/csvtool/ErrorCsv.java` | n/a — excepción; la recorre FormatoCsvTest | n/a | — | AC3 |
| `src/main/java/csvtool/FormatoCsv.java` → `src/main/java/csvtool/Tabla.java` | n/a — FormatoCsvTest ya usa la Tabla real | n/a | — | AC3 |
| `src/main/java/csvtool/FormatoJson.java` → `src/main/java/csvtool/Tabla.java` | n/a — FormatoJsonTest ya usa la Tabla real | n/a | — | AC1 |
| `src/main/java/csvtool/Tabla.java` → `src/main/java/csvtool/ErrorCsv.java` | n/a — excepción; la recorre TablaTest | n/a | — | AC5 |
