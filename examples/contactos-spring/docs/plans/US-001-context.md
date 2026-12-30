---
us_id: "US-001"
us_title: "Administrar contactos"
us_points: 5
us_priority: "alta"
us_file: "docs/user-stories/US-001.md"
hu_source: "docs/user-stories/{US_ID}.md"
hu_type: "nueva funcionalidad"
bdd: true
phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
profile: "spring-rest"
architecture_pattern: "layered"
architecture_doc: "none"
architecture_match: unknown
project_context: false
---

# Contexto de Ejecución — US-001

## Notas
- BDD aplica: la HU agrega operaciones que se observan por HTTP.
- El proyecto es nuevo: solo existen la clase de arranque y `ArquitecturaTest`.
- El criterio 8 se comprueba en dos partes: un escenario verifica que la página responde y que todas las operaciones están descriptas. Probar una operación desde la página queda como verificación manual.
