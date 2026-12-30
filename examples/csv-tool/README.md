# CSV Tool

Herramienta de línea de comandos para archivos CSV. Usa solo la biblioteca estándar de Java.

| Comando | Qué hace |
| --- | --- |
| `convert entrada.csv salida.json` | Convierte un CSV en una lista de objetos JSON |
| `filter entrada.csv columna valor` | Muestra las filas donde la columna tiene ese valor exacto |
| `--help` | Muestra la ayuda |

Termina con código 0 si salió bien y 1 si hubo un error. Los archivos están en UTF-8.

## Uso

Hace falta Java 21 o posterior. Maven se descarga solo.

```bash
./mvnw package
java -jar target/csv-tool-0.1.0-SNAPSHOT.jar --help
```

## Cómo se hizo

Es el ejemplo de [claude-dev-kit-java](../../README.md): la historia [US-001](docs/user-stories/US-001.md) pasó por las diez fases de `/implement-us`. Los artefactos quedaron en el repositorio:

| Fase | Artefacto |
| --- | --- |
| 0 y 2 | [Contexto](docs/plans/US-001-context.md) y [plan](docs/plans/US-001-plan.md) |
| 1 y 6 | [Escenarios](src/test/resources/features/US-001-filtrar-y-convertir-archivos-csv.feature) |
| 3 a 5 | [Diseño de los tests](docs/plans/US-001-test-design.md) |
| 7 | [Informe de calidad](quality/reports/US-001-quality.json) |
| 9 | [Reporte final](docs/reports/US-001-report.md) |

La historia [US-002](docs/user-stories/US-002.md) está sin implementar, para probar el kit. Compilá el kit, instalalo en esta carpeta y abrí Claude Code acá:

```bash
java -jar ../../target/kit.jar install --profile generic-java
claude
```

Después, en Claude Code: `/implement-us US-002`.
