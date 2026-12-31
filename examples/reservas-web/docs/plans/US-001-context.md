---
us_id: "US-001"
us_title: "Reservar desde el navegador"
us_points: 5
us_priority: "alta"
us_file: "docs/user-stories/US-001.md"
hu_source: "docs/user-stories/{US_ID}.md"
hu_type: "nueva funcionalidad"
bdd: true
phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
profile: "spring-webapp"
architecture_pattern: "layered"
architecture_doc: "none"
architecture_match: unknown
project_context: false
---

# Contexto de Ejecución — US-001

## Notas
- BDD aplica: la HU agrega páginas.
- El proyecto es nuevo: solo existen la clase de arranque y `ArquitecturaTest`.
- Las reglas están en otro módulo, `ar.edu.ejemplo:reservas`. Se usa su `api`.
- El criterio 7 se verifica a mano: depende de cómo se ve la página.
