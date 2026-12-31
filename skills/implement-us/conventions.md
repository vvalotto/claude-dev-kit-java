# Convenciones — implement-us

Reglas comunes que cumplen **todos los archivos de fase** y el orquestador (`SKILL.md`). Si una fase las contradice, vale este archivo.

---

## 1. Instrucción contra ejemplo

Un agente no distingue solo entre lo que debe ejecutar y lo que es ilustración. Por eso:

- **Todo paso es una instrucción en lenguaje natural, en segunda persona imperativa** ("Ejecutá", "Verificá", "Escribí"), con el comando o la acción exacta. Un bloque de código nunca va suelto: lo precede la orden que lo justifica.
- **Un paso marcado con 🔴 es obligatorio y mecánico**: ejecuta un comando y no se avanza hasta que termine bien (precondiciones, tracking, validaciones, aprobación). Un paso sin marca es trabajo del agente (leer, decidir, escribir) y se hace igual, **en el orden en que aparece**.
- **Un ejemplo se presenta como ejemplo** ("Ejemplo:", "Formato:"). No se ponen implementaciones completas de código dentro de una fase: lo que se implementa sale del plan y de las guías del perfil.
- **Nada depende de la conversación.** El agente puede estar en una sesión nueva: todo lo que necesita sale de los artefactos (`artifacts.md`).
- Se escribe en voseo, sin estimaciones de tiempo (PRIN-001).

---

## 2. Esqueleto de un archivo de fase

```markdown
# Fase N: {Nombre}

**Objetivo:** {una frase}

> **📌 Instrucción de ejecución:** Seguir este archivo de arriba a abajo, en el orden en que aparecen los pasos. No saltar ni reordenar.

**Principios** (opcional: las reglas propias de la fase)

## Paso 1 🔴 — Verificar precondiciones      # comandos de .claude/kit y artefactos previos
## Paso 2 🔴 — Iniciar tracking              # kit track start-phase N "Nombre"
## Paso 3… — {pasos de trabajo}
## Paso k 🔴 — STOP — Presentar y obtener aprobación   # Fases 1, 2 y 8; en las demás, informar el resultado
## ✅ Checklist de Salida
## Paso n 🔴 — Cerrar tracking               # kit track end-phase N (--approved si aprobó el usuario)

**Fase anterior:** …   **Siguiente fase:** …
```

Excepciones: la Fase 0 inicia el tracking después de crearlo (`init`). La Fase 9 cierra además la US con `kit track end`.

---

## 3. Aprobación

El usuario decide con **tres respuestas**, y solo con ellas:

| Respuesta | Efecto |
|-----------|--------|
| **[aprobar]** | La fase avanza. |
| **[ajustar {indicación}]** | El agente aplica lo indicado, vuelve a validar y presenta de nuevo. |
| **[rechazar]** | El agente pregunta el motivo y vuelve al paso o fase que corresponda. |

Cualquier otra respuesta (un "ok", un "dale", una duda) **no se interpreta como aprobación**: el agente pregunta cuál de las tres opciones corresponde. Solo **[aprobar]** avanza.

**Cuándo se pide:** en tres momentos, antes de cerrar el tracking de la fase.

| Fase | Qué aprueba el usuario |
|------|------------------------|
| 1 | Escenarios BDD |
| 2 | Plan de implementación |
| 8 | Documentación, con el resumen de lo implementado |

La Fase 0 no pide aprobación: el usuario decide perfil, BDD y umbrales dentro de sus pasos.

**Las demás fases (3, 4, 5, 6, 7 y 9)** muestran su resultado y siguen solas, siempre que pasen sus verificaciones y su checklist de salida. Se detienen a consultar al usuario únicamente si:

- hay que apartarse del plan aprobado: un componente, una firma o una dependencia que no figura, o un contrato ambiguo;
- hay que cambiar un escenario ya aprobado;
- una métrica de calidad no alcanza su umbral y no se pudo corregir (§4);
- un criterio se verifica a mano (Fase 6);
- algo sigue fallando después de 2 intentos (§6).

Si el usuario interviene en cualquier fase, se atiende antes de seguir.

El paso de aprobación se presenta con el encabezado `🚫 STOP` y termina con las tres respuestas. El agente espera: no sigue por su cuenta mientras no haya **[aprobar]**.

---

## 4. Excepciones de calidad

Un umbral no se relaja para que pase una fase. Si el usuario decide que una métrica no aplica a un componente, lo dice con sus palabras:

`[aceptar excepción {métrica}: {motivo}]`

El agente no propone ni concede excepciones por su cuenta. La excepción se registra con `.claude/kit quality {US_ID} --accept {métrica}="{motivo}"`, cubre solo esa métrica y queda en `quality.json` y en el reporte final.

---

## 5. Verificación mecánica

Lo que se puede comprobar con un comando no se comprueba "a ojo". Cada fase valida con el programa del kit, y los artefactos que genera o consume están en `artifacts.md`. Un comando que falla detiene la fase.

- Los comandos se corren **desde la raíz del proyecto** y empiezan siempre con `.claude/kit`. En el texto se abrevian como `kit …`.
- Terminan con código 0 si la verificación pasó, 1 si hay algo que corregir y 2 si los argumentos están mal. `.claude/kit {comando} --help` muestra sus opciones.
- Los tests se corren con `kit test`, que distingue tres situaciones que Maven mezcla: el código **no compila**, un test **falla** o **no se ejecutó** ningún test.
- El nombre de la clase decide cuándo corre un test: `*Test` es unitario, `*IT` es de integración y `*BddTest` ejecuta los escenarios. Con otro nombre, ninguna fase lo tiene en cuenta.
- En un proyecto de varios módulos, las rutas se escriben desde la raíz (`reservas/src/main/java/…`). `{modulo}` es la carpeta que tiene el `pom.xml` más cercano; si el proyecto tiene un solo módulo, ese tramo no va.

---

## 6. Cuando algo falla

1. Leé el mensaje completo del error; no asumas la causa.
2. Ubicá la fase donde está el origen (puede ser una anterior): el diagnóstico de cada fase dice a cuál volver.
3. Corregí en esa fase y repetí desde sus validaciones, no solo el paso que falló.
4. Tras **2 intentos** fallidos, informá al usuario y no sigas por tu cuenta.

Un checklist de salida incompleto impide cerrar la fase. Un ítem no se marca sin haberlo verificado.

---

## 7. Cierre y retorno

Al terminar, la fase cierra su tracking, informa **una línea** de resultado y **devuelve el control al orquestador** (`SKILL.md`). La fase no decide cuál es la siguiente: eso lo resuelve el orquestador según `phases` del contexto.

---

## 8. Ajustes personales

`.claude/kit-local.md` tiene los ajustes de quien trabaja en esta copia del proyecto. Git no lo sube. Puede no existir.

| Puede | No puede |
|-------|----------|
| Cambiar cómo se comunica el agente: detalle, términos que explica, idioma de la conversación | Quitar alguna de las tres aprobaciones ni darlas por hechas |
| Pedir detenciones de más | Saltear fases, validaciones o tests |
| Describir la máquina: puertos, rutas, herramientas | Cambiar umbrales, perfil, división en módulos, nombres o rutas |
| Agregar pasos propios que no modifiquen los artefactos | Cambiar el formato o el idioma de lo que se sube a Git |

La prueba es una: **lo que se sube a Git tiene que ser igual de válido para cualquiera del equipo.**

- Si un ajuste choca con la columna derecha, vale la regla del proyecto. Avisalo **en una línea**, una vez, y seguí.
- Si el ajuste le serviría a todo el equipo, sugerí llevarlo a `CLAUDE.md` o a `docs/plans/PROJECT-CONTEXT.md`. No lo hagas sin que lo pidan.
- No copies los ajustes personales en ningún artefacto.

---

**Referenciado por:** `SKILL.md` y todos los archivos de fase.
