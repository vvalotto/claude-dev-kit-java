# Fase 6: Validación BDD

**Objetivo:** Implementar los steps de los escenarios aprobados en la Fase 1 y verificar, de forma mecánica, que **todos** se ejecutan y pasan.

> **📌 Instrucción de ejecución:** Seguir este archivo de arriba a abajo, en el orden en que aparecen los pasos. No saltar ni reordenar.

**Principios**

- BDD verifica el comportamiento **desde el punto de vista del usuario**, entrando por el **punto de entrada público** del sistema (UI, API o fachada). La Fase 5 verifica el uso entre clases; esta, el comportamiento que prometen los criterios de aceptación.
- El código propio es real; solo se sustituye el borde externo (red, terceros, reloj). Los `Then` verifican resultados **observables** en el punto de entrada, nunca atributos internos de las clases.
- Un escenario que nunca se ejecutó no falla: no aparece. Por eso el cierre de la fase es un cruce mecánico entre el `.feature` y los resultados que escribe Cucumber, no la lectura del resumen de los tests.

---

## Paso 1 🔴 — Verificar precondiciones

```bash
.claude/kit context {US_ID}
```

Leé `bdd` de `docs/plans/{US_ID}-context.md`:

- `bdd: false` → esta fase **no aplica**. No ejecutes ningún otro paso y devolvé el control al orquestador (`SKILL.md`).
- `bdd: true` → seguí.

Si `docs/plans/{US_ID}-test-design.md` tiene la sección `## Verificación manual`, anotá los números de esos criterios como `{MANUAL}` (por ejemplo `3,5`). Si no existe la sección, `{MANUAL}` queda vacío y omitís `--manual` en los comandos siguientes.

```bash
.claude/kit plan {US_ID} --criteria {M} --complete
.claude/kit feature {US_ID} --criteria {M} --manual {MANUAL}
.claude/kit test unit
.claude/kit test integration
```

`{M}` es la cantidad de criterios de aceptación de la HU. Si alguno falla, **no avances**: volvé a la fase que corresponda.

---

## Paso 2 🔴 — Iniciar tracking

```bash
.claude/kit track start-phase 6 "Validación BDD"
```

---

## Paso 3 — Cargar la configuración

Leé:

1. `bdd_config` del perfil (`.claude/skills/implement-us/customizations/{profile}.json`). Todas sus claves son opcionales.
2. Las plantillas `.claude/templates/bdd/Steps.java.tpl` (o la que indique `bdd_config.steps_template`) y `.claude/templates/bdd/BddTest.java.tpl`: son la **estructura de referencia**; no las copies literal.
3. La guía de diseño del perfil (`design_guide`): punto de entrada público, clases base del proyecto.
4. El `{US_ID}-{slug}.feature`, en `src/test/resources/features/` del módulo que eligió la Fase 1: sus escenarios y su redacción exacta.

---

## Paso 4 — Implementar los steps

En el módulo del `.feature`, dentro de `src/test/java`:

1. **Clase que ejecuta los escenarios:** `{Modulo}BddTest.java`. Hay **una por módulo**: si ya existe, no la toques. Si no, creála con la plantilla. Ejecuta todos los `.feature` de la carpeta, así un escenario nuevo no queda afuera.
2. **Steps:** `{Tema}Steps.java`, en el paquete que esa clase indica en `GLUE_PROPERTY_NAME` o en uno que esté adentro.

Reglas:

- Cada step coincide con la redacción exacta del `.feature`. Un mismo texto puede estar en **una sola** clase del módulo: si dos lo definen, Cucumber falla. Antes de escribir un paso, buscá si ya existe. Los que comparten varios `.feature` van en una clase aparte.
- `Given` prepara el estado por el punto de entrada o con los datos de prueba; `When` ejecuta la acción del usuario; `Then` verifica lo que el usuario puede observar (texto en pantalla, código HTTP y cuerpo, archivo producido).
- El estado compartido entre steps vive en atributos de la clase: Cucumber crea un objeto nuevo por escenario. Los escenarios son independientes entre sí; nada de atributos `static`.
- Si hay que esperar algo, esperá el evento o la condición con un tiempo límite; nunca con `Thread.sleep`.
- Si los escenarios usan una base de datos, arrancala una sola vez para todos, en una clase de apoyo aparte de los steps, y vaciá la base en cada escenario.
- Los criterios de `{MANUAL}` no tienen escenario: no los implementes acá.

---

## Paso 5 🔴 — Ejecutar

```bash
.claude/kit test bdd
.claude/kit test all
```

Es la primera vez que corre todo junto. La segunda corrida confirma que BDD no rompió las fases anteriores. Si un paso no tiene quien lo ejecute, Cucumber lo informa como `undefined`: el texto no coincide o la clase está fuera del paquete indicado.

---

## Paso 6 🔴 — Cruzar el feature con los resultados

```bash
.claude/kit bdd-results {US_ID} --criteria {M} --manual {MANUAL}
```

Comprueba que:

- cada `Scenario:` del `.feature` aparece ejecutado en los resultados (si falta, no corrió);
- ninguno falló, dio error, quedó saltado ni pasó sin ejecutar pasos;
- cada `AC1…AC{M}` (salvo los de `{MANUAL}`) tiene al menos un escenario pasando.

Si falla, seguí con el Paso 7. No avances hasta que pase.

---

## Paso 7 — Diagnosticar fallos

Leé el mensaje completo del escenario fallido y ubicá el origen:

- **La implementación no cumple el escenario** → reabrí la tarea (`- [ ] T{n}`) y volvé a la Fase 3.
- **El step está mal escrito** (redacción que no coincide, datos mal preparados) → corregilo acá.
- **El escenario está mal redactado o es ambiguo** → proponele el cambio al usuario. Cualquier modificación del `.feature` debe volver a pasar `kit feature {US_ID} --criteria {M} --manual {MANUAL}` y contar con su **[aprobar]**. Si el cambio toca la lógica de la HU, volvé a la Fase 1.

Repetí los Pasos 5 y 6. Si tras 2 intentos de corrección sigue fallando, informá al usuario antes de continuar.

---

## Paso 8 🔴 — Informar el resultado y confirmar lo manual

Mostrale al usuario la tabla `ACn → escenario → resultado`, tomada de `kit bdd-results`, y el resultado de `kit test all`.

- **Sin criterios manuales** (`{MANUAL}` vacío): seguí sin esperar respuesta.
- **Con criterios manuales:** nadie más que el usuario los puede comprobar.

> **🚫 STOP — Solo con criterios manuales.** Mostrale el procedimiento de `## Verificación manual` y pedile una de estas tres respuestas (vocabulario común, ver `conventions.md`):
>
> - **[aprobar]** — los comprobó y cumplen; se avanza.
> - **[ajustar {indicación}]** — modificá, repetí los Pasos 5 y 6 y volvé a presentar.
> - **[rechazar]** — preguntá el motivo y volvé al Paso 4, o a la Fase 3 si el problema está en la implementación.
>
> Cualquier otra respuesta no se interpreta: preguntá cuál de las tres opciones corresponde.

---

## ✅ Checklist de Salida

- [ ] `kit bdd-results {US_ID} --criteria {M}` pasó sin errores.
- [ ] `kit test all` pasa completo.
- [ ] Los steps entran por el punto de entrada público y verifican resultados observables.
- [ ] Los criterios de verificación manual fueron confirmados por el usuario (si hay).

Si algún ítem queda sin marcar, no cierres la fase.

---

## Paso 9 🔴 — Cerrar tracking

```bash
.claude/kit track end-phase 6
```

Si el usuario confirmó criterios manuales, agregá `--approved`.

Informá en una línea: `✅ Fase 6 completa: {N} escenarios pasando para {M} criterios`. Devolvé el control al orquestador (`SKILL.md`), que decide la próxima fase.

---

**Fase anterior:** [Fase 5: Tests de Integración](./phase-5-integration-tests.md)
**Siguiente fase:** [Fase 7: Quality Gates](./phase-7-quality-gates.md)
