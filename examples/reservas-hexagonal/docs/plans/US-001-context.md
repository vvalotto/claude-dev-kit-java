---
us_id: "US-001"
us_title: "Reservar un recurso"
us_points: 5
us_priority: "alta"
us_file: "docs/user-stories/US-001.md"
hu_source: "docs/user-stories/{US_ID}.md"
hu_type: "nueva funcionalidad"
bdd: true
phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
profile: "hexagonal-ddd-bc"
architecture_pattern: "hexagonal"
architecture_doc: "none"
architecture_match: unknown
project_context: false
---

# Contexto de Ejecución — US-001

## Notas
- BDD aplica: la HU agrega dos comandos con comportamiento observable desde la línea de comandos.
- El proyecto es nuevo: solo existe `bootstrap`, con `main` vacío y `ArquitecturaTest`. No hay código con qué comparar la arquitectura.
- División en módulos: uno por contexto (`por-bc`).
