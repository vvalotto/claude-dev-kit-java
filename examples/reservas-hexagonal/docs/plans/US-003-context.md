---
us_id: "US-003"
us_title: "Ver los horarios ocupados de un día"
us_points: 3
us_priority: "alta"
us_file: "docs/user-stories/US-003.md"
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

# Contexto de Ejecución — US-003

## Notas
- BDD aplica: agrega un comando y cambia lo que pasa cuando varias personas reservan a la vez con el archivo.
- El código sigue la arquitectura del perfil, y `ArquitecturaTest` lo comprueba.
- `AgendasEnArchivo` no cumple hoy el contrato de `Agendas.guardar`: reescribe el archivo con lo que leyó antes. Lo corrige esta historia.
