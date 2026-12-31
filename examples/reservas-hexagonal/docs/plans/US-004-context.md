---
us_id: "US-004"
us_title: "Reconocer una reserva por un código fácil de recordar"
us_points: 3
us_priority: "alta"
us_file: "docs/user-stories/US-004.md"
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

# Contexto de Ejecución — US-004

## Notas
- BDD aplica: cambian el número de una reserva y lo que muestra la agenda.
- El código sigue la arquitectura del perfil, y `ArquitecturaTest` lo comprueba.
- Cambia un escenario de la US-003: la agenda ahora dice quién reservó.
- `reservas-web` usa este módulo. Hay que adaptarlo a los cambios de la `api` y del handler, sin cambiar lo que muestra: eso es de su US-002.
