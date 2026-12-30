---
us_id: "US-002"
us_title: "Compartir las reservas en una base de datos"
us_points: 5
us_priority: "alta"
us_file: "docs/user-stories/US-002.md"
hu_source: "docs/user-stories/{US_ID}.md"
hu_type: "nueva funcionalidad"
bdd: true
phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
profile: "hexagonal-ddd-bc"
architecture_pattern: "hexagonal"
architecture_doc: "none"
architecture_match: true
project_context: false
---

# Contexto de Ejecución — US-002

## Notas
- BDD aplica: cambia lo que pasa cuando varias personas reservan a la vez y cuando la base no responde.
- El código sigue la arquitectura del perfil, y `ArquitecturaTest` lo comprueba.
- Los tests usan un PostgreSQL real que descarga Maven. No hace falta Docker ni instalar la base.
