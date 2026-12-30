# Reporte de Implementación: US-003 - Ordenar filas y elegir columnas

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-003 |
| **Título** | Ordenar filas y elegir columnas |
| **Perfil** | generic-java |
| **Prioridad** | media |
| **Puntos** | 3 |
| **Fecha del reporte** | 2026-12-30 |
| **Tiempo efectivo** | 17m 43s |

## Resumen ejecutivo

La herramienta suma dos comandos: `sort` muestra las filas de un CSV ordenadas por una columna y `select` muestra solo las columnas elegidas, en el orden pedido. Los cinco criterios se cumplen y no quedaron excepciones de calidad.

La Fase 7 rechazó la primera versión porque `CsvTool.elegir` superaba la complejidad máxima. Se dividió el método, sin cambiar el umbral, y se repitieron las Fases 3 a 7.

La regla de columna numérica de US-002 pasó de `Resumen` a `Columna`, para que `stats` y `sort` compartan una sola definición. Los tests de `Resumen` pasan sin cambios.

## Componentes implementados

- ✅ **T1 — Columna (record)**: `src/main/java/csvtool/Columna.java` (cubre AC2)
- ✅ **T2 — Resumen (record)**: `src/main/java/csvtool/Resumen.java` (cubre AC2)
- ✅ **T3 — Tabla (record)**: `src/main/java/csvtool/Tabla.java` (cubre AC1, AC2, AC3, AC4)
- ✅ **T4 — Integración: CsvTool**: `src/main/java/csvtool/CsvTool.java` (cubre AC1, AC2, AC3, AC4, AC5)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | ordena las filas de menor a mayor | ✅ pasa |
| AC1 | las filas con el mismo valor conservan el orden original | ✅ pasa |
| AC2 | una columna numérica se ordena por número | ✅ pasa |
| AC2 | una columna con números y textos se ordena como texto | ✅ pasa |
| AC2 | los valores vacíos van al final en una columna numérica | ✅ pasa |
| AC2 | los valores vacíos van al final en una columna de texto | ✅ pasa |
| AC3 | muestra las columnas en el orden en que se piden | ✅ pasa |
| AC3 | muestra una sola columna | ✅ pasa |
| AC4 | ordenar por una columna que no existe | ✅ pasa |
| AC4 | elegir una columna que no existe | ✅ pasa |
| AC5 | la ayuda incluye los comandos nuevos | ✅ pasa |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 76 |
| Integración | 16 |
| Escenarios BDD | 11 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 7 | ≤ 10 |
| Cobertura (líneas y ramas) | 97.52% | ≥ 95.0% |

CodeGuard: 0 error(es) y 0 advertencia(s).

## Deuda técnica

- **Orden de los textos:** se compara carácter por carácter, así que las mayúsculas van antes que las minúsculas y las letras con tilde después de la `z`. No es el orden alfabético del español.
- **Números muy largos:** se comparan como `double`, igual que en `stats`. Dos números de más de 15 dígitos que difieren solo en los últimos pueden quedar como empate.
- **Filas con un único valor vacío:** `select` de una sola columna las muestra como líneas vacías, y `FormatoCsv` ignora esas líneas al leer. Si la salida se guarda y se vuelve a leer, esas filas se pierden.

## Próximos pasos

- Sumar US-003 a las historias que verifica `.github/workflows/build.yml` en la raíz del repositorio; hoy nombra solo US-001 y US-002.
- Decidir si el ejemplo necesita otra historia sin implementar para practicar: US-003 cumplía ese papel.

## Lecciones aprendidas

- **Funcionó:** extraer la regla de columna numérica antes de usarla en `sort`. Los tests de US-002 permitieron hacerlo sin riesgo para `stats`.
- **Funcionó:** los pasos BDD de las historias anteriores alcanzaron para los escenarios nuevos, sin escribir ninguno.
- **A mejorar:** prever en el plan la complejidad del punto de entrada. Cada comando nuevo suma ramas en el mismo método, y eso se vio recién en la Fase 7.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 1s |
| 1 | Generación de Escenarios BDD | 1m 54s |
| 2 | Generación del Plan de Implementación | 22s |
| 3 | Implementación Guiada por Tareas | 2m 34s |
| 4 | Tests Unitarios | 43s |
| 5 | Tests de Integración | 1m 2s |
| 6 | Validación BDD | 24s |
| 7 | Quality Gates | 2m 55s |
| 3 | Implementación Guiada por Tareas | 31s |
| 4 | Tests Unitarios | 17s |
| 5 | Tests de Integración | 34s |
| 6 | Validación BDD | 18s |
| 8 | Documentación | 6m 14s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-003-plan.md`, los resultados de Cucumber, `quality/reports/US-003-quality.json` y el tracking.*
