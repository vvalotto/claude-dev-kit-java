# Fase 7: Quality Gates

**Objetivo:** Medir la calidad del código **de los componentes afectados por esta US** (los archivos del plan) con números objetivos y dejar el resultado en `quality/reports/{US_ID}-quality.json`, que leen las Fases 8 y 9.

> **📌 Instrucción de ejecución:** Seguir este archivo de arriba a abajo, en el orden en que aparecen los pasos. No saltar ni reordenar.

**Principios**

- Se mide **solo lo que esta US creó o modificó**: los archivos `.java` de producción que lista el plan. No se mide el proyecto completo ni se calcula el alcance con `git diff`.
- El análisis estático lo hace **CodeGuard**, de Software Limpio para Java. La cobertura la mide **JaCoCo** con todos los tests del proyecto, porque CodeGuard no la mide.
- **DesignReviewer no se ejecuta acá.** Corre al final de cada iteración, y ArchitectAnalyst al cerrar el sprint: comparan clases entre sí y necesitan el código completo.
- Los umbrales son **del proyecto**, en `softwarelimpio.toml` (los dejó la Fase 0). Esta fase no los cambia ni los relaja.
- Un comando ejecuta las herramientas, compara y escribe el informe. El agente **no calcula ni escribe el JSON a mano**.

---

## Paso 1 🔴 — Verificar precondiciones

```bash
.claude/kit context {US_ID}
.claude/kit plan {US_ID} --criteria {M} --complete
.claude/kit test all
```

`{M}` es la cantidad de criterios de aceptación de la HU. Si alguno falla, **no avances**: volvé a la fase que corresponda (plan incompleto → Fase 3; tests rojos → la fase del test que falla).

---

## Paso 2 🔴 — Iniciar tracking

```bash
.claude/kit track start-phase 7 "Quality Gates"
```

---

## Paso 3 — Ejecutar la puerta de calidad

```bash
.claude/kit quality {US_ID}
```

El comando:

1. toma los archivos `.java` de producción del plan (los de `src/main/java`, de cualquier módulo);
2. los analiza con CodeGuard;
3. corre todos los tests y mide la cobertura (líneas y ramas) **solo de esos archivos**, aunque los ejecuten tests de otro módulo;
4. compara con los umbrales de `softwarelimpio.toml` y falla si falta la cobertura mínima;
5. escribe `quality/reports/{US_ID}-quality.json` con `estado` calculado y termina con código 1 si es `RECHAZADO`.

| Umbral | Clave en `softwarelimpio.toml` |
|--------|--------------------------------|
| Complejidad ciclomática máxima por método | `[codeguard]` → `max_cyclomatic_complexity` |
| Cobertura mínima | `[claude-dev-kit]` → `min_coverage` |

**Qué rechaza:**

- un hallazgo de `security` o de `complexity`, de cualquier gravedad;
- un hallazgo de gravedad `error` de cualquier otra verificación;
- una cobertura menor que la mínima, o un archivo del plan excluido de JaCoCo;
- lo que no se midió: CodeGuard no analizó todos los archivos, o no ejecutó `security` o `complexity`.

El resto (estilo, Javadoc, imports sin uso, código muerto) no rechaza: queda en `advertencias` y se muestra en el Paso 5.

Si el comando termina con código 0, andá al Paso 5.

---

## Paso 4 — Diagnosticar un rechazo

Leé `hallazgos` en `quality/reports/{US_ID}-quality.json` y decidí según la métrica:

| Métrica en falla | Origen | Vuelve a |
|------------------|--------|----------|
| `codeguard`, `cc` | La forma del código | **Fase 3**: reabrí la tarea del componente (`- [ ] T{n}`) y corregilo ahí |
| `cobertura` | Faltan casos de caja blanca | **Fase 4**: los casos que cubren cada rama (una CC alta implica más casos mínimos) |

Una complejidad alta se corrige **partiendo el método**, no subiendo el umbral. Después de corregir, volvé a ejecutar el Paso 1 y el Paso 3.

**Nunca** edites `softwarelimpio.toml`, excluyas archivos de JaCoCo ni agregues `// NOPMD` para que pase la puerta. Si el usuario decide que una métrica no aplica a un componente (por ejemplo, código heredado que no se toca), es una **excepción**: solo vale con sus palabras `[aceptar excepción {métrica}: {motivo}]`, y se registra volviendo a ejecutar con:

```bash
.claude/kit quality {US_ID} --accept {métrica}="{motivo}"
```

`{métrica}` es una de `codeguard`, `cc`, `cobertura`. La excepción cubre únicamente esa métrica y queda en `excepciones` y `observaciones` del informe. No propongas excepciones por tu cuenta: primero intentá corregir.

Si tras 2 intentos de corrección sigue rechazado, informá al usuario antes de continuar.

---

## Paso 5 🔴 — STOP — Presentar y obtener aprobación

Presentá al usuario, tomándolo del informe (no de memoria):

- una tabla `métrica → valor → umbral → estado`;
- las `advertencias` que no bloquean;
- las `excepciones` aceptadas, si las hay.

Pedí una de estas tres respuestas (vocabulario común, ver `conventions.md`):

- **[aprobar]** — se avanza.
- **[ajustar {indicación}]** — aplicá lo indicado, repetí el Paso 3 y volvé a presentar.
- **[rechazar]** — preguntá el motivo y volvé al Paso 4.

Cualquier otra respuesta no se interpreta: preguntá cuál de las tres opciones corresponde. Solo **[aprobar]** avanza.

---

## ✅ Checklist de Salida

- [ ] `kit quality {US_ID}` terminó con `estado: APROBADO`.
- [ ] El informe `quality/reports/{US_ID}-quality.json` existe y no fue editado a mano.
- [ ] `softwarelimpio.toml` y las exclusiones de JaCoCo no fueron modificados para que pase la puerta.
- [ ] Toda excepción fue pedida por el usuario con `[aceptar excepción …]` y figura en el informe.
- [ ] El usuario respondió **[aprobar]**.

Si algún ítem queda sin marcar, no cierres la fase.

---

## Paso 6 🔴 — Cerrar tracking

```bash
.claude/kit track end-phase 7 --approved
```

Informá en una línea: `✅ Fase 7 completa: {N} archivos, complejidad máxima {CC}, cobertura {X}%`. Devolvé el control al orquestador (`SKILL.md`), que decide la próxima fase.

---

**Fase anterior:** [Fase 6: Validación BDD](./phase-6-bdd-validation.md)
**Siguiente fase:** [Fase 8: Documentación](./phase-8-documentation.md)
