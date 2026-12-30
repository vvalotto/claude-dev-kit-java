# Fase 4: Tests Unitarios — verificación y caja blanca

**Objetivo:** Completar los tests unitarios con el análisis estructural (caja blanca) del código ya implementado, y verificar la cobertura de ramas contra el umbral del proyecto. Los tests de caja negra ya existen: se escribieron en la Fase 3, antes del código.

> **📌 Instrucción de ejecución:** Seguir este archivo de arriba a abajo, en el orden en que aparecen los pasos. No saltar ni reordenar.

**Principios**

- Un test unitario prueba una función o método **de forma aislada**: toda colaboración externa (repositorio, servicio, cliente, base de datos, pantalla, reloj, archivo) se reemplaza por un doble. Sin base de datos, red ni archivos reales.
- Si un caso necesita algo real (base de datos, red, archivos, un servidor), **no es de esta fase**: anotalo en la tabla como `pasa a Fase 5` y seguí.
- La caja blanca **completa** a la caja negra: agrega los casos que las particiones no alcanzaron. No la reemplaza ni la modifica.

---

## Paso 1 🔴 — Verificar precondiciones

```bash
.claude/kit plan {US_ID} --criteria {M} --complete
.claude/kit test unit
ls docs/plans/{US_ID}-test-design.md
```

Si alguno falla, **no avances**: volvé a la Fase 3. (`{M}` es la cantidad de criterios de aceptación de la HU.)

---

## Paso 2 🔴 — Iniciar tracking

```bash
.claude/kit track start-phase 4 "Tests Unitarios"
```

---

## Paso 3 — Cargar el contexto de testing

Leé:

1. `docs/plans/{US_ID}-context.md`: `profile`.
2. El perfil `.claude/skills/implement-us/customizations/{profile}.json`: `test_framework_config` (`trivial_pieces`) y `component_structure`, que dice qué componentes solo tienen test de integración.
3. `docs/plans/{US_ID}-test-design.md`: los casos de caja negra diseñados en la Fase 3.
4. `softwarelimpio.toml`: `[claude-dev-kit] min_coverage`, el umbral del proyecto.

---

## Paso 4 🔴 — Medir la cobertura de líneas y ramas

```bash
.claude/kit coverage {US_ID}
```

Corre los tests unitarios y muestra, para los archivos del plan, las **líneas que no se ejecutan** y las **ramas que faltan** en cada `if`, `switch` o condición compuesta. Compara el total contra `min_coverage`. Termina con código 1 si no alcanza.

Los componentes que solo se prueban con algo real (según `component_structure` del perfil, los que no tienen test `unit`) no cuentan en esta fase. Nombralos con `--skip`, separados por comas:

```bash
.claude/kit coverage {US_ID} --skip {ruta1},{ruta2}
```

No uses `--skip` para otro motivo. La Fase 7 mide **todos** los archivos del plan con todos los tests.

---

## Paso 5 — Diseñar los casos de caja blanca

Para cada método o función **no trivial** de cada tarea con contrato (los triviales ya quedaron marcados `trivial` en la Fase 3; los `trivial_pieces` del perfil tampoco llevan test unitario):

1. Leé el cuerpo y enumerá: ramas (`if`/`else`, cada caso de un `switch`, `? :`), condiciones compuestas (cada operando de un `&&`/`||`), ciclos (0, 1 y N iteraciones), `try`/`catch` y cada `throw`.
2. Marcá cuáles ejerce ya un test existente (caja negra) y cuáles no, apoyándote en el reporte del Paso 4.
3. Para cada camino sin ejercer, agregá un caso a la sección `### Caja blanca` de la tarea en `docs/plans/{US_ID}-test-design.md`:

| Método | Camino / rama | Entrada que lo ejerce | Resultado esperado | Dobles |
|---|---|---|---|---|
| `Clase.metodo` | `catch (RepositorioCaido e)` | repo doble que lanza `RepositorioCaido` | lanza `ServicioNoDisponible` | repo |

4. **Rama inalcanzable** (código defensivo que ninguna entrada válida del contrato puede ejercer): no inventes un test artificial. Anotala como `inalcanzable — {motivo}` y avisale al usuario en el Paso 8: es señal de código muerto o de una partición que faltó. No la excluyas de JaCoCo en el `pom.xml` sin aprobación explícita.
5. Si el camino solo se puede ejercer con algo real, anotalo `pasa a Fase 5` e indicá la arista `A → B` (o `A → borde:{nombre}` si es un recurso externo). La Fase 5 lo toma como fila de su tabla.

---

## Paso 6 — Escribir los tests de caja blanca

Escribilos en el mismo archivo de test del componente, con las mismas reglas de la Fase 3:

- un test por camino; `@ParameterizedTest` para varios valores, con un primer dato que nombre el camino (`"repositorio caído"`, `"lista vacía"`);
- un comportamiento por test, con estructura preparar, ejecutar, verificar;
- dobles en las fronteras, escritos a mano o con Mockito si el proyecto ya lo usa;
- aserciones sobre el resultado o sobre interacciones que forman parte del contrato; nunca sobre atributos privados ni sobre el orden de llamadas internas.

**No modifiques los tests de caja negra** para que pasen. Si un test de la Fase 3 resulta incorrecto, informalo al usuario antes de tocarlo.

---

## Paso 7 🔴 — Ejecutar y cerrar la cobertura

```bash
.claude/kit coverage {US_ID}            # con el mismo --skip del Paso 4, si lo hubo
```

Repetí los Pasos 5 y 6 hasta que:

- todos los tests pasen;
- se alcance `min_coverage`;
- toda rama alcanzable esté ejercida (quedan sin cubrir solo las marcadas `inalcanzable` o `pasa a Fase 5`).

---

## Paso 8 🔴 — STOP — Presentar y obtener aprobación

Presentá al usuario:

- la tabla completa de `docs/plans/{US_ID}-test-design.md`: por método, caja negra (particiones y límites) y caja blanca;
- la cantidad de tests y la cobertura de líneas y ramas contra el umbral, con los archivos que quedaron fuera por `--skip`;
- las ramas `inalcanzable` y los casos `pasa a Fase 5`, si hay.

Pedí una de estas tres respuestas (vocabulario común, ver `conventions.md`):

- **[aprobar]** — se avanza.
- **[ajustar {indicación}]** — modificá, repetí el Paso 7 y volvé a presentar.
- **[rechazar]** — preguntá el motivo y volvé al Paso 5, o a la Fase 3 si el problema está en la implementación.

Cualquier otra respuesta no se interpreta: preguntá cuál de las tres opciones corresponde. Solo **[aprobar]** avanza.

---

## ✅ Checklist de Salida

- [ ] `kit test unit` pasa completo.
- [ ] `kit coverage {US_ID}` alcanza el `min_coverage` de `softwarelimpio.toml`.
- [ ] Toda rama alcanzable está ejercida; las demás están anotadas en `docs/plans/{US_ID}-test-design.md`.
- [ ] Cada método no trivial tiene su fila de caja negra y, si corresponde, de caja blanca.
- [ ] Ningún test unitario usa base de datos, red ni archivos reales.
- [ ] El usuario respondió **[aprobar]**.

Si algún ítem queda sin marcar, no cierres la fase.

---

## 🚫 Si un test falla — Protocolo de recuperación

1. Leé el output completo del error; no asumas la causa.
2. Identificá dónde está el problema:
   - **Implementación** (el test es correcto): reabrí la tarea marcando `- [ ] T{n}` en el plan, volvé a la Fase 3, corregí y regresá acá.
   - **Test de caja blanca** (mal escrito, doble mal armado): corregilo en esta fase.
   - **Test de caja negra**: informá al usuario antes de modificarlo; si el contrato es ambiguo, volvé a la Fase 2.
3. Volvé a ejecutar el Paso 7. No avances hasta que todo pase.
4. Si tras 2 intentos de corrección sigue fallando, informá al usuario antes de continuar.

---

## Paso 9 🔴 — Cerrar tracking

```bash
.claude/kit track end-phase 4 --approved
```

Informá en una línea: `✅ Fase 4 completa: {N} tests, cobertura {X}%`. Devolvé el control al orquestador (`SKILL.md`), que decide la próxima fase.

---

**Fase anterior:** [Fase 3: Implementación Guiada por Tareas](./phase-3-implementation.md)
**Siguiente fase:** [Fase 5: Tests de Integración](./phase-5-integration-tests.md)
