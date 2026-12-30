# Plan de Implementación: US-003 - Ordenar filas y elegir columnas

## Información de la Historia

**US:** US-003
**Título:** Ordenar filas y elegir columnas
**Prioridad:** media
**Puntos:** 3
**Perfil:** generic-java
**Patrón:** generic

## Resumen

**Como** analista de datos
**Quiero** ordenar las filas de un archivo CSV y quedarme con algunas columnas
**Para** preparar los datos que voy a compartir

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | `sort` muestra las filas de menor a mayor; los empates conservan el orden original | T3, T4 |
| AC2 | `sort` compara números si la columna es numérica (criterio 4 de US-002) y textos si no; los vacíos van al final | T1, T2, T3, T4 |
| AC3 | `select` muestra solo las columnas nombradas, en el orden en que se piden | T3, T4 |
| AC4 | Columna inexistente: error que la nombra y código 1, en los dos comandos | T3, T4 |
| AC5 | `--help` incluye `sort` y `select` | T4 |

## Tareas

- [x] T1 — Columna (record)
  - `src/main/java/csvtool/Columna.java`: nombre y valores de una columna, y la regla que decide si es numérica
  - Contrato:
    - `record Columna(String nombre, List<String> valores)` — visible solo en el paquete; copia la lista
    - `boolean Columna.esNumerica()` — verdadero si tiene al menos un valor no vacío y todos sus valores no vacíos son números — ninguna excepción
  - Cubre: AC2
- [x] T2 — Resumen (record)
  - `src/main/java/csvtool/Resumen.java`: pasa a usar la regla de `Columna`, para que `stats` y `sort` compartan una sola definición de columna numérica
  - Contrato:
    - `static Resumen Resumen.de(Tabla tabla)` — sin cambios de firma ni de comportamiento
  - Cubre: AC2
- [x] T3 — Tabla (record)
  - `src/main/java/csvtool/Tabla.java`: suma las operaciones de ordenar filas y elegir columnas
  - Contrato:
    - `Tabla Tabla.ordenar(String columna)` — otra tabla con todas las filas ordenadas de menor a mayor por esa columna; compara números si la columna es numérica y, si no, textos carácter por carácter; los empates conservan el orden original y las filas con el valor vacío van al final — lanza `ErrorCsv` que nombra la columna si no existe
    - `Tabla Tabla.elegir(List<String> nombres)` — otra tabla con todas las filas y solo las columnas nombradas, en ese orden; precondición: al menos un nombre — lanza `ErrorCsv` que nombra la primera columna que no existe
  - Cubre: AC1, AC2, AC3, AC4
- [x] T4 — Integración: CsvTool
  - `src/main/java/csvtool/CsvTool.java`: agrega los comandos `sort` y `select`, y los incluye en la ayuda
  - Contrato: ninguno — conecta `Tabla.ordenar` y `Tabla.elegir` con `Archivos` y `FormatoCsv` ya existentes, y actualiza el texto de ayuda (`AYUDA`)
  - Cubre: AC1, AC2, AC3, AC4, AC5

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `Columna` (`src/main/java/csvtool/Columna.java`) | no | crear (T1) |
| `Resumen` (`src/main/java/csvtool/Resumen.java`) | sí | modificar (T2) |
| `Tabla` (`src/main/java/csvtool/Tabla.java`) | sí | modificar (T3) |
| `CsvTool` (`src/main/java/csvtool/CsvTool.java`) | sí | modificar (T4) |
| `Archivos` (`src/main/java/csvtool/Archivos.java`) | sí | reutilizar |
| `FormatoCsv` (`src/main/java/csvtool/FormatoCsv.java`) | sí | reutilizar |
| `ErrorCsv` (`src/main/java/csvtool/ErrorCsv.java`) | sí | reutilizar |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** ninguna
