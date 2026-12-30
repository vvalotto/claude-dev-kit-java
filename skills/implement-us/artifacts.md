# Mapa de Artefactos — implement-us

Fuente de verdad de las **rutas** que el skill `/implement-us` lee y escribe. Las fases y el orquestador citan este mapa en vez de definir rutas por su cuenta. Si una ruta cambia, se cambia acá.

---

## Estructura

```
{PROJECT_ROOT}/
├── pom.xml                             # módulos, bibliotecas y plugins (entrada, no artefacto)
├── softwarelimpio.toml                 # umbrales de calidad y fuentes del proyecto (entrada)
├── CHANGELOG.md  README.md             # Fase 8
├── {architecture_doc}                  # documento de arquitectura del proyecto (ruta en el contexto)
├── docs/
│   ├── plans/
│   │   ├── PROJECT-CONTEXT.md          # opcional
│   │   ├── {US_ID}-us.md               # copia de la HU cuando la fuente es externa
│   │   ├── {US_ID}-context.md
│   │   ├── {US_ID}-plan.md
│   │   └── {US_ID}-test-design.md
│   └── reports/{US_ID}-report.md
├── {modulo}/                           # sin este nivel si el proyecto tiene un solo módulo
│   ├── pom.xml
│   ├── src/main/java/{paquete}/        # código de producción
│   ├── src/test/java/{paquete}/        # {Clase}Test, {Origen}{Destino}IT, {Tema}Steps, {Modulo}BddTest
│   ├── src/test/resources/features/{US_ID}-{slug}.feature
│   └── target/bdd-results.xml          # resultado de los escenarios (transitorio)
├── quality/reports/{US_ID}-quality.json
└── .claude/
    ├── kit                             # programa que usan las fases
    ├── config.json                     # perfil y división en módulos
    └── tracking/{US_ID}-tracking.json
```

El código de producción lo ubica el perfil (`component_structure`) y lo lista el plan, con la ruta desde la raíz del proyecto. Los tests van en el mismo módulo y paquete que la clase que prueban, y su nombre decide en qué fase corren (`conventions.md` §5).

---

## Tabla de artefactos

| Artefacto | Ruta | Lo produce | Lo consume | Se verifica con |
|-----------|------|-----------|------------|-----------------|
| Contexto de proyecto (opcional) | `docs/plans/PROJECT-CONTEXT.md` | El usuario, si el proyecto se aparta del perfil | Fase 0 | — |
| HU externa | `docs/plans/{US_ID}-us.md` | Fase 0 | Fases 1, 2 | `kit context` (`us_file` existe) |
| Contexto de la US | `docs/plans/{US_ID}-context.md` | Fase 0 | Fases 1–9 | `kit context {US_ID}` |
| Feature BDD | `{modulo}/src/test/resources/features/{US_ID}-{slug}.feature` | Fase 1 | Fases 2, 6, 9 | `kit feature {US_ID} --criteria {M}` |
| Plan | `docs/plans/{US_ID}-plan.md` | Fase 2 | Fases 3–9 | `kit plan {US_ID} --criteria {M}` (`--complete` desde la Fase 3) |
| Diseño de tests | `docs/plans/{US_ID}-test-design.md` | Fases 1, 3, 4, 5 | Fases 4, 5, 6, 9 | `kit edges {US_ID} --check` (sección Integración) |
| Código de producción | según el perfil | Fase 3 | Fases 4–9 | `kit plan {US_ID} --complete` |
| Tests unitarios | `{modulo}/src/test/java/…/{Clase}Test.java` | Fases 3 (caja negra) y 4 (caja blanca) | Fases 7, 9 | `kit test unit` y `kit coverage {US_ID}` |
| Tests de integración | `{modulo}/src/test/java/…/{Origen}{Destino}IT.java` | Fase 5 | Fases 7, 9 | `kit test integration` |
| Steps BDD y clase que los ejecuta | `{modulo}/src/test/java/…/{Tema}Steps.java` y `{Modulo}BddTest.java` | Fase 6 | Fases 6, 7 | `kit bdd-results {US_ID}` |
| Resultado de los escenarios | `{modulo}/target/bdd-results.xml` | Fase 6 (Cucumber) | Fases 6, 9 | `kit bdd-results {US_ID}` |
| Informe de calidad | `quality/reports/{US_ID}-quality.json` | Fase 7 (`kit quality`) | Fases 8, 9 | `kit quality {US_ID} --check` |
| Documentación | `CHANGELOG.md`, `README.md`, `architecture_doc` | Fase 8 | — | `kit docs {US_ID}` |
| Reporte final | `docs/reports/{US_ID}-report.md` | Fase 9 (`kit report` + agente) | — (entrega) | `kit report {US_ID} --check` |
| Tracking | `.claude/tracking/{US_ID}-tracking.json` | `kit track` (Fase 0 en adelante) | Fase 9 | `kit track status` |

`kit …` se invoca como `.claude/kit …`, desde la raíz del proyecto. `{M}` es la cantidad de criterios de aceptación de la HU.

---

## Detalle de los artefactos

### `{US_ID}-context.md`
Encabezado YAML plano (lo valida `kit context`): `us_id`, `us_title`, `us_points`, `us_priority`, `us_file`, `hu_source`, `hu_type`, `bdd`, `phases` (lista de fases a ejecutar; el orquestador salta las demás), `profile`, `architecture_pattern`, `architecture_doc`, `architecture_match` y `project_context`. Después del encabezado, notas de las decisiones.

### `{US_ID}-plan.md`
Tareas `- [ ] T{n} — Nombre (tipo)`, un checkbox por componente. Cada tarea declara `Cubre: ACn` y `Contrato:` (firmas públicas, o `ninguno — motivo`), con sus archivos como subitems. La Fase 3 marca las tareas; el plan no se modifica después (el estado final está en los checkboxes).

### `{US_ID}-test-design.md`
Un solo archivo, con secciones que agregan fases distintas:

| Sección | La agrega | Contenido |
|---------|-----------|-----------|
| `## Verificación manual` | Fase 1 | Criterios que un test no puede ejecutar: `ACn \| motivo \| cómo verificarlo` |
| `## T{n} — {nombre}` | Fase 3 | Casos de caja negra (particiones y límites) por método del contrato |
| `### Caja blanca` (dentro de cada tarea) | Fase 4 | Casos de ramas, excepciones y ciclos; los que pasan a integración |
| `## Integración` | Fase 5 | Una fila por dependencia entre archivos propios |

### `quality/reports/{US_ID}-quality.json`
Lo escribe `kit quality`; el agente no lo edita. Campos: `us_id`, `fecha`, `herramienta`, `archivos`, `metricas` (`codeguard`, `cc_max`, `cc_promedio`, `coverage`), `tests` (`unitarios`, `integracion`), `umbrales` (`cc_max`, `coverage_min`), `hallazgos`, `advertencias`, `excepciones`, `estado` (`APROBADO` / `RECHAZADO`) y `observaciones`. `coverage` es `null` si los archivos no tienen código que ejecutar.

### `docs/reports/{US_ID}-report.md`
Lo genera `kit report` desde los artefactos anteriores; el agente completa solo cuatro secciones marcadas (resumen, deuda técnica, próximos pasos, lecciones).

---

## Entradas de configuración

| Qué | Dónde |
|-----|-------|
| Umbrales de calidad | `softwarelimpio.toml`: `[codeguard] max_cyclomatic_complexity` y `[claude-dev-kit] min_coverage` |
| Fuentes del proyecto (historias y arquitectura) | `softwarelimpio.toml`: `[claude-dev-kit.sources]` |
| Módulos, bibliotecas y plugins | `pom.xml` de la raíz y de cada módulo |
| División en módulos elegida | `.claude/config.json` (`module_layout`), si el perfil define `module_layouts` |
| Perfil activo | `.claude/config.json` (`profile`) y `.claude/skills/implement-us/customizations/{perfil}.json` |
| Guía de diseño del perfil | `.claude/skills/implement-us/guides/{perfil}.md` |

---

**Referenciado por:** `SKILL.md` y todos los archivos de fase.
**Mantenimiento:** actualizar este archivo cuando una fase cree, mueva o deje de usar un artefacto.
