---
us_id: "US-001"
us_title: "Reservar desde el mostrador"
us_points: 5
us_priority: "alta"
us_file: "docs/user-stories/US-001.md"
hu_source: "docs/user-stories/{US_ID}.md"
hu_type: "nueva funcionalidad"
bdd: true
phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
profile: "javafx-mvc"
architecture_pattern: "mvc"
architecture_doc: "none"
architecture_match: unknown
project_context: false
---

# Contexto de Ejecución — US-001

## Notas
- BDD aplica: la HU agrega una ventana.
- El proyecto es nuevo.
- Las reglas están en otro módulo, `ar.edu.ejemplo:reservas`. Se usa su `api`.
- El criterio 7 no tiene escenario: lo prueba un test de integración que usa solo el teclado, y se confirma a mano.
