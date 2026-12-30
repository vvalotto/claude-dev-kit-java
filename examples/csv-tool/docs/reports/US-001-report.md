# Reporte de Implementación: US-001 - Filtrar y convertir archivos CSV

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-001 |
| **Título** | Filtrar y convertir archivos CSV |
| **Perfil** | generic-java |
| **Prioridad** | alta |
| **Puntos** | 5 |
| **Fecha del reporte** | 2026-12-30 |
| **Tiempo efectivo** | 4m 45s |

## Resumen ejecutivo

La herramienta filtra y convierte archivos CSV desde la línea de comandos, con mensajes de error claros y códigos de salida. Los seis criterios pasan en siete escenarios. La Fase 4 encontró un error que las pruebas de caja negra no veían: un valor vacío entre comillas, solo en su línea, se perdía. Se corrigió antes de seguir.

## Componentes implementados

- ✅ **T1 — ErrorCsv (excepción)**: `src/main/java/csvtool/ErrorCsv.java`, `src/main/java/csvtool/package-info.java` (cubre AC4, AC5)
- ✅ **T2 — Tabla (record)**: `src/main/java/csvtool/Tabla.java` (cubre AC1, AC2, AC5)
- ✅ **T3 — FormatoCsv (clase con lógica)**: `src/main/java/csvtool/FormatoCsv.java` (cubre AC1, AC2, AC3)
- ✅ **T4 — FormatoJson (clase con lógica)**: `src/main/java/csvtool/FormatoJson.java` (cubre AC1, AC3)
- ✅ **T5 — Archivos (recurso)**: `src/main/java/csvtool/Archivos.java` (cubre AC1, AC4)
- ✅ **T6 — CsvTool (punto de entrada)**: `src/main/java/csvtool/CsvTool.java` (cubre AC1, AC2, AC4, AC5, AC6)
- ✅ **T7 — Integración**: `pom.xml` (cubre AC6)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | convierte las filas a JSON | ✅ pasa |
| AC2 | muestra solo las filas que coinciden | ✅ pasa |
| AC2 | sin coincidencias muestra solo el encabezado | ✅ pasa |
| AC3 | conserva las comas y comillas de los valores | ✅ pasa |
| AC4 | el archivo no existe | ✅ pasa |
| AC5 | la columna no existe | ✅ pasa |
| AC6 | muestra la ayuda | ✅ pasa |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 34 |
| Integración | 6 |
| Escenarios BDD | 7 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 9 | ≤ 10 |
| Cobertura (líneas y ramas) | 97.86% | ≥ 95.0% |

CodeGuard: 0 error(es) y 1 advertencia(s).

## Deuda técnica

- `FormatoCsv.java`, línea 52: un comentario supera por una letra el largo máximo de línea. CodeGuard lo informa como advertencia.
- El mensaje de una fila incompleta cuenta filas, no líneas del archivo: si un valor tiene un salto de línea, los números no coinciden.

## Próximos pasos

- US-002: combinar y resumir archivos CSV.

## Lecciones aprendidas

- Dejar todo el acceso al disco en una sola clase permitió probar el resto sin archivos.
- Buscar un caso para cada rama encontró un error real, aunque la cobertura ya superaba el mínimo.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 0s |
| 1 | Generación de Escenarios BDD | 0s |
| 2 | Generación del Plan de Implementación | 0s |
| 3 | Implementación Guiada por Tareas | 2m 20s |
| 4 | Tests Unitarios | 48s |
| 5 | Tests de Integración | 14s |
| 6 | Validación BDD | 21s |
| 7 | Quality Gates | 10s |
| 8 | Documentación | 3s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-001-plan.md`, los resultados de Cucumber, `quality/reports/US-001-quality.json` y el tracking.*
