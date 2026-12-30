# Changelog

Formato: [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [Sin publicar]

### Agregado

- [US-001] Filtrar y convertir archivos CSV: los comandos `filter` y `convert`, para automatizar el procesamiento desde la línea de comandos.
- [US-002] Combinar y resumir archivos CSV: los comandos `merge` y `stats`, para unir varios archivos y revisar su contenido antes de procesarlo.
- [US-003] Ordenar filas y elegir columnas: los comandos `sort` y `select`, para preparar los datos antes de compartirlos.

### Corregido

- `stats` y `sort` ya no toman como números textos como `NaN` o `10d`.
