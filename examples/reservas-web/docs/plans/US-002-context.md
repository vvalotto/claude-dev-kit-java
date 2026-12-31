---
us_id: "US-002"
us_title: "Ver en la lista quién reservó y con qué código"
us_points: 2
us_priority: "alta"
us_file: "docs/user-stories/US-002.md"
hu_source: "docs/user-stories/{US_ID}.md"
hu_type: "mejora de comportamiento"
bdd: true
phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
profile: "spring-webapp"
architecture_pattern: "layered"
architecture_doc: "none"
architecture_match: true
project_context: false
---

# Contexto de Ejecución — US-002

## Notas
- BDD aplica: cambia lo que el socio ve en la lista de horarios.
- No hay documento de arquitectura. Se comparó con el código: los paquetes `config` y `reservas/web` siguen el perfil, y `ArquitecturaTest` controla las capas.
- Las reglas están en otro módulo, `ar.edu.ejemplo:reservas`. El instalado ya incluye su US-004: `ReservasApi.Turno` trae `numero` y `nombre`.
- Cambia una decisión de la US-001: los horarios ocupados ahora dicen quién reservó. Hay que actualizar el test que lo comprueba.
