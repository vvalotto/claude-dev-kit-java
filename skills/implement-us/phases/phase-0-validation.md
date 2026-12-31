# Fase 0: Validación de Contexto

**Objetivo:** Verificar que el entorno y el proyecto están listos para los quality gates, obtener y congelar la Historia de Usuario, decidir si lleva BDD y generar el archivo de contexto que guía todas las fases siguientes.

> **📌 Instrucción de ejecución:** Seguir este archivo de arriba a abajo, en el orden en que aparecen los pasos. No saltar ni reordenar.

---

## Antes de empezar — ¿ya hay un contexto para esta US?

Ejecutá:

```bash
ls docs/plans/{US_ID}-context.md 2>/dev/null
```

Si **no existe**, seguí con el Paso 1.

Si **existe** (la sesión anterior se interrumpió), validalo:

```bash
.claude/kit context {US_ID}
```

- Si es válido, preguntá al usuario:
  - **[retomar]** — conservá el contexto existente, no repitas esta fase y devolvé el control al orquestador (`SKILL.md`), que determina la próxima fase según el **tracking**; los artefactos solo orientan si no hay tracking o no coincide con ellos. Si el tracking muestra la Fase 0 todavía en curso, primero completá el Checklist de Salida y cerrala con el Paso 9.
  - **[rehacer]** — empezá desde el Paso 1; el contexto se sobrescribe en el Paso 7 y el tracking anterior se descarta en el Paso 5.
- Si es inválido, informá qué claves faltan y empezá desde el Paso 1.

Esperá una de esas dos respuestas. No asumas ninguna.

---

## Paso 1 🔴 — Determinar el perfil activo

1. Leé la clave `profile` de `.claude/config.json` (la genera `kit install`). Ese valor es `{PROFILE}`.
   - Si el archivo o la clave no existen (instalación manual), preguntá al usuario qué perfil de `.claude/skills/implement-us/customizations/` aplica y registralo en `.claude/config.json` para no volver a preguntar.
2. Confirmá que existe `.claude/skills/implement-us/customizations/{PROFILE}.json`.

   > **🚫 STOP — No avances si ese archivo no existe.** Informá al usuario y esperá su indicación.

3. Si existe `docs/plans/PROJECT-CONTEXT.md`, leelo.
   - **Precedencia:** lo que `PROJECT-CONTEXT.md` documenta sobre arquitectura, rutas y estructura **prevalece sobre el perfil**. Anotá qué difiere del perfil para registrarlo en el Paso 7.
4. Determiná `{ARCHITECTURE_PATTERN}`: el definido en `PROJECT-CONTEXT.md` si lo redefine; si no, `variables.architecture_pattern.default` del perfil; y si el perfil no lo define, `generic`.

---

## Paso 2 🔴 — Verificar entorno y herramientas

Ejecutá:

```bash
.claude/kit tools
```

El comando revisa, según el perfil activo:

| Qué | Por qué |
|-----|---------|
| Java 21 o posterior | Es el mínimo del kit y de CodeGuard |
| Maven: el *wrapper* del proyecto (`mvnw`) o el del sistema (`mvn`) | Compila y corre los tests en las Fases 3 a 9 |
| CodeGuard (`.claude/lib/codeguard.jar`) | Fases 7 y 8. Lo instala `kit install` |
| JUnit | Fases 3 a 7 |
| JaCoCo, el plugin que mide la cobertura | Fases 4 y 7 |
| Failsafe, el plugin que corre los tests de integración | Fases 5 y 7 |
| ArchUnit y el test de las capas (`test_framework_config.architecture_test`), si el perfil lo define | Fases 3 a 7: controla que cada clase use solo lo que su capa permite |
| `git` | Es un aviso, no bloquea |
| Ajustes personales y archivos del kit cambiados en esta copia | Es un aviso, no bloquea |

Si avisa que hay **archivos del kit cambiados**, mostráselos al usuario en una línea y recordale que no conviene subirlos a Git sin acordarlo con el equipo. Seguí sin esperar respuesta.

Si termina con **código 1**, lista lo que falta. Según el caso:

- **No hay `pom.xml`:** el proyecto es nuevo. Proponé crearlo a partir de `.claude/templates/maven/pom.xml`, o de la plantilla que indique la guía de diseño del perfil, y preguntá los datos entre llaves (`groupId`, `artifactId` y nombre). Agregá `target/` a `.gitignore`: ahí deja Maven lo que genera. Si la guía de diseño del perfil tiene la sección «Preparar un proyecto nuevo», seguila.
- **Falta Maven:** proponé agregar el *wrapper*, que descarga la versión de Maven que usa el proyecto, así nadie tiene que instalarla. Copiá `mvnw` y `mvnw.cmd` de `.claude/templates/maven/` a la raíz, `maven-wrapper.properties` a `.mvn/wrapper/`, y dale permiso de ejecución con `chmod +x mvnw`.
- **Falta JUnit, JaCoCo o Failsafe:** proponé agregar al `pom.xml` de la raíz solo esos bloques de esa misma plantilla. No cambies la versión de lo que ya está.
- **Falta ArchUnit o el test de las capas:** proponé agregarlos como indica la guía de diseño del perfil, en «Preparar un proyecto nuevo» o, en un perfil propio, en «Test de las capas».
- **Falta Java o CodeGuard:** los instala el usuario. Para CodeGuard, tiene que volver a ejecutar `.claude/kit install`.

> **🚫 STOP — Faltan herramientas.** Mostrale al usuario qué falta y el cambio que proponés, y esperá su confirmación antes de tocar el `pom.xml` o agregar archivos. Volvé a ejecutar el comando hasta que termine sin errores.

Cucumber no se verifica acá: se verifica en el Paso 4, una vez decidido si la HU lleva BDD.

---

## Paso 3 🔴 — Preparar el proyecto para los quality gates

Los umbrales de calidad son **del proyecto** y viven en `softwarelimpio.toml`, en la raíz. CodeGuard y el kit los leen de ahí, de modo que el valor es el mismo en tu máquina, en CI y en este skill. El perfil solo aporta valores **sugeridos** para cuando el proyecto todavía no definió los suyos.

### 3.1 Leer lo que el proyecto ya define

Si existe `softwarelimpio.toml`, buscá estas claves:

| Umbral | Clave |
|--------|-------|
| Complejidad ciclomática máxima por método | `[codeguard]` → `max_cyclomatic_complexity` |
| Cobertura mínima, en porcentaje de líneas y ramas | `[claude-dev-kit]` → `min_coverage` |

### 3.2 Completar lo que falta con los valores sugeridos

Los valores sugeridos están en `quality_gates` del perfil: `cyclomatic_complexity.max_per_function` y `coverage.min_percent`.

Presentale al usuario **solo los valores que faltan** y pedile que los confirme o los ajuste. Esperá su respuesta. Después escribí en `softwarelimpio.toml` (creálo si no existe) únicamente las claves que faltaban, sin pisar las que ya estaban:

```toml
[codeguard]
max_cyclomatic_complexity = {cc_max}

[claude-dev-kit]
min_coverage = {coverage_min}
```

> No desactives la verificación `javadoc` de CodeGuard: la Fase 8 la usa.

Esta decisión se toma **una sola vez por proyecto**: en las US siguientes los umbrales ya están y no se vuelven a preguntar.

### 3.3 Comprobar la división en módulos

Un módulo es una parte del proyecto con su propia carpeta y su propio `pom.xml`. El `pom.xml` de la raíz los lista en `<modules>`; si no tiene esa sección, el proyecto tiene uno solo.

Leé `module_layout` en `.claude/config.json`:

- **No está:** el perfil no define divisiones. Vale la que muestran los `pom.xml`. Seguí.
- **Está:** buscá esa opción en `module_layouts.options` del perfil y compará los módulos que describe con los del `pom.xml`. Un proyecto recién empezado puede no tener todavía todos los módulos; eso no es una diferencia.

> **🚫 STOP — Si los módulos existentes siguen otra división**, mostrale la diferencia al usuario. Se corrige la configuración (`.claude/kit install --modules {division}`) o se reorganiza el código, que es una tarea aparte. No sigas con las dos versiones en desacuerdo.

### 3.4 Comprobar los nombres de los tests

El kit decide qué test corre en cada fase por el final del nombre de su clase: `*Test` (unitarios), `*IT` (integración) y `*BddTest` (escenarios). Buscá clases de test con otro final:

```bash
find . -path "*/src/test/java/*" -not -path "*/target/*" \( -name "Test*.java" -o -name "*Tests.java" -o -name "*TestCase.java" \)
```

Si aparece alguna, avisale al usuario que las fases **no la van a ejecutar** y ofrecele cambiarle el nombre. No renombres nada sin su confirmación.

---

## Paso 4 🔴 — Obtener la Historia de Usuario y decidir BDD

### 4.1 Fuente de la HU

Buscá la fuente guardada del proyecto en `softwarelimpio.toml`:

```toml
[claude-dev-kit.sources]
hu = "docs/user-stories/{US_ID}.md"   # ruta o patrón local, o: "github-issues", "jira"
```

- Si existe, mostrásela al usuario para confirmar.
- Si no existe, preguntale dónde está la HU (documento local, GitHub Issue, Jira u otro sistema), y guardá la respuesta en esa clave. Es la única vez que se pregunta por proyecto.

### 4.2 Leer la HU

Leela de esa fuente con la herramienta que corresponda (archivo local, `gh issue view`, el conector de Jira disponible). Extraé:

- Título
- Criterios de aceptación
- Puntos de estimación (un número entero; si la HU no los tiene, usá `0`)
- Prioridad

> **🚫 STOP — Si no podés acceder a la fuente**, pedile al usuario que pegue el texto de la HU. No continúes sin el texto completo.

> **🚫 STOP — Si la HU no tiene criterios de aceptación**, informalo. Sin criterios no se pueden generar escenarios ni un plan verificable. Esperá a que el usuario los agregue.

### 4.3 Congelar la HU

- Si la fuente es un **archivo local**, no copies nada: `us_file` apunta a ese archivo.
- Si la fuente es **externa** (Issue, ticket u otro), guardá una copia en `docs/plans/{US_ID}-us.md` con este formato, y `us_file` apunta a ella:

```markdown
# {US_ID} — {US_TITLE}

Fuente: {fuente} (leída el {fecha})

{descripción de la HU}

## Criterios de aceptación

1. ...
```

Desde acá, **las demás fases leen siempre `us_file`** y no vuelven a la fuente original. Si la HU cambia en la fuente mientras se implementa, el skill sigue trabajando contra esta copia.

### 4.4 Decidir BDD — una sola confirmación

La decisión depende de una pregunta: **¿esta HU cambia el comportamiento observable del sistema?**

| Respuesta | BDD |
|-----------|-----|
| Sí: funcionalidad nueva, mejora de comportamiento o corrección de un bug | ✅ Sí (en un bug, un escenario que reproduce el error) |
| No: refactorización, eliminación de code smells, configuración, documentación | ❌ No |

Presentale al usuario, en un solo mensaje, lo que entendiste de la HU y la propuesta:

> **HU:** {US_ID} — {US_TITLE} ({puntos} puntos, prioridad {prioridad})
> **Criterios de aceptación:** {cantidad} — {resumen}
> **Tipo:** {etiqueta libre: nueva funcionalidad / mejora / bug / refactorización / otro}
> **BDD propuesto:** {Sí / No} — {motivo en una frase}
>
> Respondé:
> - **[confirmar]** para continuar
> - **[sin-bdd]** para forzar sin BDD
> - **[con-bdd]** para forzar con BDD
> - **[ajustar]** si algo de lo leído o de la propuesta es incorrecto

Esperá una de esas respuestas. Si el usuario escribe otra cosa (una pregunta, un comentario), respondela y volvé a pedir la confirmación: **no la asumas**.

### 4.5 Si BDD aplica

```bash
.claude/kit tools --bdd
```

Si falta Cucumber, aplicá el mismo 🚫 STOP del Paso 2: los bloques están en la plantilla de `pom.xml` del Paso 2, marcados «Solo con BDD».

---

## Paso 5 🔴 — Iniciar tracking

Recién ahora están disponibles el título y los puntos de la HU. `{PRODUCT}` es el valor de `--producto` o, si no se indicó, el default `main`.

```bash
.claude/kit track init {US_ID} "{US_TITLE}" {STORY_POINTS} {PRODUCT}
.claude/kit track start-phase 0 "Validación de Contexto"
```

Si la US ya tiene tracking y el usuario eligió **[rehacer]**, agregá `--replace` a `init`: descarta el tiempo medido antes. Si `init` avisa que ya existe tracking y nadie eligió rehacer, no uses `--replace`: informá y preguntá.

> Los pasos 1 a 4 quedan fuera del tracking: son verificaciones y una confirmación del usuario.

---

## Paso 6 🔴 — Validar la arquitectura de referencia

El objetivo es comprobar que el perfil activo describe la arquitectura real del proyecto.

1. **Ubicá la documentación de arquitectura.** Buscá primero la fuente guardada en `softwarelimpio.toml` (`[claude-dev-kit.sources]` → `architecture`). Si no hay, buscá en este orden: `docs/architecture*.md`, `ARCHITECTURE.md`, la sección de arquitectura del `README.md`. Si no encontrás ninguna, preguntale una vez al usuario si existe y dónde, y guardá la respuesta; si no está documentada, guardá `none`.
2. **Compará** el `{ARCHITECTURE_PATTERN}` del Paso 1 con esa documentación y con la estructura real: módulos, paquetes y las rutas base que define `component_structure` del perfil.
3. Registrá el resultado en `architecture_match`:
   - `true` — coinciden.
   - `false` — hay una discrepancia. **Avisale al usuario en una línea**, indicando qué difiere, y sugerile correr `/adapt-project`, que crea un perfil propio, o documentarla en `docs/plans/PROJECT-CONTEXT.md` si es algo puntual. **No frenes la ejecución.**
   - `unknown` — no hay documentación ni código con qué comparar (proyecto nuevo).

---

## Paso 7 🔴 — Generar el archivo de contexto

Creá `docs/plans/{US_ID}-context.md`: un encabezado YAML que las fases leen y validan, y notas en prosa debajo. Escribí los textos entre comillas.

```markdown
---
us_id: "{US_ID}"
us_title: "{US_TITLE}"
us_points: {STORY_POINTS}
us_priority: "{prioridad}"
us_file: "{ruta del archivo de la HU}"
hu_source: "{fuente}"
hu_type: "{etiqueta libre}"
bdd: {true | false}
phases: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]
profile: "{PROFILE}"
architecture_pattern: "{ARCHITECTURE_PATTERN}"
architecture_doc: "{ruta | none}"
architecture_match: {true | false | unknown}
project_context: {true | false}
---

# Contexto de Ejecución — {US_ID}

## Notas
- {Justificación de la decisión de BDD}
- {Diferencias con el perfil documentadas en PROJECT-CONTEXT.md, si las hay}
- {Discrepancia de arquitectura, si architecture_match es false}
```

Reglas:

- `phases` es la lista **final** de fases a ejecutar. Sin BDD se omiten la 1 y la 6: `[0, 2, 3, 4, 5, 7, 8, 9]`.
- El contexto **no guarda umbrales**: las fases los leen de `softwarelimpio.toml`, que es la única fuente.
- Las rutas de los artefactos no se copian acá: se leen de `.claude/skills/implement-us/artifacts.md`, que es la fuente de verdad.

---

## Paso 8 🔴 — Validar el archivo de contexto

```bash
.claude/kit context {US_ID}
```

El comando verifica que estén todas las claves, que los valores tengan el tipo esperado y que `profile` apunte a un perfil existente. Si falla, indica qué clave falta o es inválida: corregila en `docs/plans/{US_ID}-context.md` y volvé a ejecutarlo **una vez**. Si sigue fallando, informá al usuario y no continúes.

---

## ✅ Checklist de Salida

Antes de avanzar, confirmá que:
- [ ] El perfil activo fue determinado y `customizations/{PROFILE}.json` existe
- [ ] `kit tools` terminó sin errores
- [ ] Los umbrales están definidos en `softwarelimpio.toml`, confirmados por el usuario
- [ ] La división en módulos configurada coincide con los `pom.xml`
- [ ] La HU fue leída, tiene criterios de aceptación y `us_file` existe en disco
- [ ] El usuario confirmó explícitamente la decisión de BDD
- [ ] `kit context {US_ID}` terminó sin errores (Paso 8)

---

## Paso 9 🔴 — Cerrar tracking

```bash
.claude/kit track end-phase 0
```

---

**Siguiente fase:** [Fase 1: Generación de Escenarios BDD](./phase-1-bdd.md) si `bdd: true`; si no, [Fase 2: Generación del Plan de Implementación](./phase-2-planning.md).
