# CSV Tool

Herramienta de línea de comandos para archivos CSV. Usa solo la biblioteca estándar de Java.

| Comando | Qué hace |
| --- | --- |
| `convert entrada.csv salida.json` | Convierte un CSV en una lista de objetos JSON |
| `filter entrada.csv columna valor` | Muestra las filas donde la columna tiene ese valor exacto |
| `merge origen1.csv origen2.csv... salida.csv` | Combina dos o más archivos CSV en uno solo, en el orden indicado |
| `stats entrada.csv` | Muestra la cantidad de filas, columnas y valores vacíos, y el promedio, mínimo y máximo de cada columna numérica |
| `sort entrada.csv columna` | Muestra las filas ordenadas de menor a mayor por esa columna: por número si es numérica y, si no, por texto. Los valores vacíos van al final |
| `select entrada.csv columna1 columna2...` | Muestra solo esas columnas, en el orden en que se piden |
| `--help` | Muestra la ayuda |

Termina con código 0 si salió bien y 1 si hubo un error. Los archivos están en UTF-8.

## Uso

Hace falta Java 21 o posterior. Maven se descarga solo.

```bash
./mvnw package
java -jar target/csv-tool-0.1.0-SNAPSHOT.jar --help
```

## Cómo se hizo

Es el ejemplo de [claude-dev-kit-java](../../README.md): las historias [US-001](docs/user-stories/US-001.md), [US-002](docs/user-stories/US-002.md) y [US-003](docs/user-stories/US-003.md) pasaron por las diez fases de `/implement-us`. Los artefactos quedaron en el repositorio:

| Fase | Artefacto |
| --- | --- |
| 0 y 2 | Contexto ([US-001](docs/plans/US-001-context.md), [US-002](docs/plans/US-002-context.md), [US-003](docs/plans/US-003-context.md)) y plan ([US-001](docs/plans/US-001-plan.md), [US-002](docs/plans/US-002-plan.md), [US-003](docs/plans/US-003-plan.md)) |
| 1 y 6 | Escenarios ([US-001](src/test/resources/features/US-001-filtrar-y-convertir-archivos-csv.feature), [US-002](src/test/resources/features/US-002-combinar-y-resumir-archivos-csv.feature), [US-003](src/test/resources/features/US-003-ordenar-filas-y-elegir-columnas.feature)) |
| 3 a 5 | Diseño de los tests ([US-001](docs/plans/US-001-test-design.md), [US-002](docs/plans/US-002-test-design.md), [US-003](docs/plans/US-003-test-design.md)) |
| 7 | Informe de calidad ([US-001](quality/reports/US-001-quality.json), [US-002](quality/reports/US-002-quality.json), [US-003](quality/reports/US-003-quality.json)) |
| 9 | Reporte final ([US-001](docs/reports/US-001-report.md), [US-002](docs/reports/US-002-report.md), [US-003](docs/reports/US-003-report.md)) |

Para probar el kit, escribí una historia nueva en `docs/user-stories/`, con el formato de las anteriores. Compilá el kit, instalalo en esta carpeta y abrí Claude Code acá:

```bash
java -jar ../../target/kit.jar install --profile generic-java
claude
```

Después, en Claude Code: `/implement-us US-004`.
