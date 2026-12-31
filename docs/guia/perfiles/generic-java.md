# Tutorial: `generic-java`

Para herramientas de línea de comandos, bibliotecas y programas sin framework. No impone capas: pide clases chicas, datos que no cambian y que la lógica no toque archivos ni la hora directamente.

Si es la primera vez que usás el kit, hacé antes la [primera historia](../primera-historia.md): explica las preguntas iniciales y las aprobaciones, que acá no se repiten.

Vamos a hacer una herramienta para archivos CSV. Es la historia del ejemplo [csv-tool](../../../examples/csv-tool/README.md), así que al final podés comparar.

## Preparar

```bash
mkdir csv-tool
cd csv-tool
git init
java -jar ruta/a/kit.jar install --profile generic-java
mkdir -p docs/user-stories
curl -fL -o docs/user-stories/US-001.md https://raw.githubusercontent.com/vvalotto/claude-dev-kit-java/main/examples/csv-tool/docs/user-stories/US-001.md
```

## Implementar

En Claude Code, dentro de esa carpeta: `/implement-us US-001`.

En el plan vas a ver una pieza por responsabilidad: leer y escribir archivos, interpretar el formato, filtrar, y un punto de entrada que solo las conecta. Si una clase hace dos de esas cosas, pedí que la divida.

## Probar

```bash
./mvnw package
printf 'nombre,ciudad\nAna,Paraná\nBeto,Rosario\n' > prueba.csv
java -jar target/csv-tool-0.1.0-SNAPSHOT.jar filter prueba.csv ciudad Paraná
```

Tiene que mostrar el encabezado y la fila de Ana. El nombre del `.jar` depende del `artifactId` y la versión que elegiste.

## Comparar

El [plan](../../../examples/csv-tool/docs/plans/US-001-plan.md) y el [reporte](../../../examples/csv-tool/docs/reports/US-001-report.md) del ejemplo muestran una solución posible. La tuya puede tener otras clases y estar igual de bien: lo que tiene que coincidir son los criterios.

## Cómo seguir

El ejemplo tiene dos historias más: [combinar y resumir](../../../examples/csv-tool/docs/user-stories/US-002.md), y [ordenar y elegir columnas](../../../examples/csv-tool/docs/user-stories/US-003.md). La segunda modifica clases de la anterior, y sirve para ver cómo el kit cambia código existente.
