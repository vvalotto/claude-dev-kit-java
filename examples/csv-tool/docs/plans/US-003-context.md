---
us_id: "US-003"
us_title: "Ordenar filas y elegir columnas"
us_points: 3
us_priority: "media"
us_file: "docs/user-stories/US-003.md"
hu_source: "docs/user-stories/{US_ID}.md"
hu_type: "nueva funcionalidad"
bdd: true
phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
profile: "generic-java"
architecture_pattern: "generic"
architecture_doc: "none"
architecture_match: true
project_context: false
---

# Contexto de Ejecución — US-003

## Notas
- BDD aplica: la HU agrega dos comandos nuevos (`sort`, `select`) con comportamiento observable desde la línea de comandos.
- `select` acepta una o más columnas; el usuario confirmó esta interpretación en la Fase 0.
- Sin diferencias con el perfil: no existe `docs/plans/PROJECT-CONTEXT.md`.
- Sin discrepancia de arquitectura: el código (`src/main/java/csvtool/*.java`, clases de responsabilidad única sin capas) coincide con el patrón `generic`. No hay documento de arquitectura (`architecture_doc: none`).
