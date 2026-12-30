# Plan de Implementación: US-001 - Filtrar y convertir archivos CSV

## Información de la Historia

**US:** US-001
**Título:** Filtrar y convertir archivos CSV
**Prioridad:** alta
**Puntos:** 5
**Perfil:** generic-java
**Patrón:** generic

## Resumen

**Como** analista de datos
**Quiero** filtrar y convertir archivos CSV desde la línea de comandos
**Para** automatizar el procesamiento de datos

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | convertir a JSON | T2, T3, T4, T5, T6 |
| AC2 | filtrar por valor exacto | T2, T3, T6 |
| AC3 | comas y comillas en los valores | T3, T4 |
| AC4 | archivo inexistente | T1, T5, T6 |
| AC5 | columna inexistente | T1, T2, T6 |
| AC6 | ayuda y códigos de salida | T6, T7 |

## Tareas

- [x] T1 — ErrorCsv (excepción)
  - `src/main/java/csvtool/ErrorCsv.java`: problema que se le explica al usuario
  - `src/main/java/csvtool/package-info.java`: para qué sirve el paquete
  - Contrato:
    - `ErrorCsv(String mensaje)`
    - `ErrorCsv(String mensaje, Throwable causa)`
  - Cubre: AC4, AC5
- [x] T2 — Tabla (record)
  - `src/main/java/csvtool/Tabla.java`: columnas y filas de un CSV, inmutables
  - Contrato:
    - `Tabla(List<String> columnas, List<List<String>> filas)` — lanza `ErrorCsv` si una fila no tiene un valor por columna; el mensaje dice qué fila es, contando desde 1
    - `Tabla Tabla.filtrar(String columna, String valor)` — lanza `ErrorCsv` con las columnas disponibles si la columna no existe
  - Cubre: AC1, AC2, AC5
- [x] T3 — FormatoCsv (clase con lógica)
  - `src/main/java/csvtool/FormatoCsv.java`: pasa de texto CSV a Tabla y al revés
  - Contrato:
    - `static Tabla FormatoCsv.leer(String texto)` — lanza `ErrorCsv` si el texto está vacío o si una comilla no se cierra; ignora las líneas vacías
    - `static String FormatoCsv.escribir(Tabla tabla)` — una línea por fila terminada en `\n`; pone comillas solo si el valor tiene coma, comilla o salto de línea
  - Cubre: AC1, AC2, AC3
- [x] T4 — FormatoJson (clase con lógica)
  - `src/main/java/csvtool/FormatoJson.java`: escribe una Tabla como lista de objetos JSON
  - Contrato:
    - `static String FormatoJson.escribir(Tabla tabla)` — un objeto por línea; todos los valores son texto
  - Cubre: AC1, AC3
- [x] T5 — Archivos (recurso)
  - `src/main/java/csvtool/Archivos.java`: lee y escribe archivos de una carpeta, en UTF-8
  - Contrato:
    - `Archivos(Path carpeta)`
    - `String Archivos.leer(String nombre)` — lanza `ErrorCsv` que nombra el archivo si no existe o no se puede leer
    - `void Archivos.escribir(String nombre, String texto)` — lanza `ErrorCsv` que nombra el archivo si no se puede escribir
  - Cubre: AC1, AC4
- [x] T6 — CsvTool (punto de entrada)
  - `src/main/java/csvtool/CsvTool.java`: interpreta los argumentos, delega y muestra el resultado
  - Contrato:
    - `CsvTool(Path carpeta, PrintStream salida, PrintStream errores)`
    - `int CsvTool.ejecutar(String... argumentos)` — devuelve el código de salida: 0 si salió bien, 1 si no
    - `static void CsvTool.main(String[] argumentos)`
  - Cubre: AC1, AC2, AC4, AC5, AC6
- [x] T7 — Integración
  - `pom.xml`: el JAR sabe qué clase ejecutar
  - Contrato: ninguno — solo configuración
  - Cubre: AC6

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| Plugin `maven-jar-plugin` (`pom.xml`) | no | crear |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** ninguna
