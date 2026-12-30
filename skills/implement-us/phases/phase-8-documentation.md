# Fase 8: Documentación

**Objetivo:** Dejar la documentación del proyecto coherente con lo que esta US implementó: Javadoc de lo público, documento de arquitectura (si la US lo cambió), CHANGELOG y README (si corresponde).

> **📌 Instrucción de ejecución:** Seguir este archivo de arriba a abajo, en el orden en que aparecen los pasos. No saltar ni reordenar.

**Principios**

- Esta fase documenta **lo que existe en el código**. No inventa estructuras ni diagramas por stack: lo que se escribe sale del plan, de los archivos implementados y de las dependencias reales (`kit edges`).
- **No toca el plan.** Su estado ya figura en los checkboxes (`kit plan --complete`); el tiempo real, las métricas y las lecciones aprendidas se registran **solo en el reporte de la Fase 9**.
- No se crean documentos nuevos de arquitectura: se actualiza el que el proyecto ya tiene (`architecture_doc` del contexto).
- Las métricas (tests, cobertura) no van en el CHANGELOG: viven en el reporte y se desactualizan.

---

## Paso 1 🔴 — Verificar precondiciones

```bash
.claude/kit context {US_ID}
.claude/kit plan {US_ID} --criteria {M} --complete
.claude/kit quality {US_ID} --check
```

`{M}` es la cantidad de criterios de aceptación de la HU. El último comprueba que el informe de calidad esté `APROBADO`. Si alguno falla, **no avances**: volvé a la fase que corresponda (Fase 7 si falta el informe de calidad).

---

## Paso 2 🔴 — Iniciar tracking

```bash
.claude/kit track start-phase 8 "Documentación"
```

---

## Paso 3 — Cargar el contexto

Leé:

1. `docs/plans/{US_ID}-context.md`: `architecture_doc` (ruta o `none`) y `profile`.
2. `docs/plans/{US_ID}-plan.md`: los archivos `.java` de producción y los componentes de cada tarea.
3. Las dependencias entre archivos que introdujo la US:

```bash
.claude/kit edges {US_ID}
```

---

## Paso 4 — Javadoc

Las clases y los métodos **públicos** de los archivos del plan deben tener Javadoc: el comentario `/** … */` de donde sale la documentación. No lo necesitan los getters, los setters ni los métodos con `@Override`. La Fase 7 solo lo advierte, así que se cierra acá. Un paquete nuevo lleva su `package-info.java` con una línea que diga para qué sirve.

Escribilo en el estilo que ya usa el proyecto (mirá archivos existentes); si no hay precedente, una línea de resumen y, solo si aporta, `@param`, `@return` y `@throws`. Lo que describan sale del **contrato del plan**: no cambies firmas ni comportamiento.

---

## Paso 5 — Documento de arquitectura

Usá `architecture_doc` del contexto. Si es `none`, **saltá este paso** e informalo en la presentación del Paso 8: no se crea un documento nuevo.

Actualizá el documento **solo si** la US trajo alguno de estos cambios:

- un componente o módulo nuevo;
- una dependencia nueva entre componentes o módulos (una arista de `kit edges` que no estaba documentada);
- una integración externa nueva;
- un cambio en los paquetes, los módulos o las capas.

Cómo:

- Describí los componentes y dependencias **tal como están** en el código y el plan, en el nivel de detalle que ya usa ese documento.
- Si el documento ya tiene diagramas (Mermaid, PlantUML), actualizalos con las aristas de `kit edges`. **No crees diagramas donde no había.**
- Si el código contradice lo que dice el documento y el desvío fue aprobado en una fase anterior, corregí el documento; si no estaba aprobado, **no lo decidas vos**: planteáselo al usuario en el Paso 8.

Si ninguno de los cambios aplica, no toques el documento.

---

## Paso 6 — CHANGELOG

Agregá **una entrada** en la sección de cambios sin publicar de `CHANGELOG.md`:

- Copiá el formato, el idioma y las categorías que ya usa el archivo. Si el proyecto no tiene `CHANGELOG.md`, creálo en formato [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/), en español, con la sección `## [Sin publicar]`.
- Formato de la entrada: `- [{US_ID}] {US_TITLE}: {una línea de qué aporta al usuario}`.
- Sin conteo de tests, cobertura ni tiempos.

---

## Paso 7 — README

Actualizalo **solo si** la US cambió alguna de estas cosas:

- una funcionalidad visible para el usuario (lista de características o ejemplos de uso);
- la forma de instalar o configurar el proyecto;
- las dependencias (agregá solo las nuevas, con la versión que declara el `pom.xml`);
- la estructura del proyecto que el README describe;
- la lista de historias o de reportes, si el README la tiene. El reporte de esta US todavía no existe, pero su ruta es siempre `docs/reports/{US_ID}-report.md`: agregá el enlace ahora.

Si no cambió nada de eso, no lo toques.

---

## Paso 8 🔴 — Verificar y obtener aprobación

```bash
.claude/kit docs {US_ID}
```

Verifica que todos los elementos públicos de los archivos del plan tengan Javadoc y que el CHANGELOG nombre la US. Si falla, corregí y repetí.

> **🚫 STOP — Presentar y obtener aprobación.** Mostrale al usuario:
>
> - un resumen de lo hecho desde que aprobó el plan: tareas, archivos creados y modificados (`git status --short`), tests, cobertura y advertencias de `quality/reports/{US_ID}-quality.json`, y las ramas `inalcanzable` de `test-design.md`, si hay. Es la última aprobación, y las fases 3 a 7 no la pidieron;
> - la lista de archivos de documentación modificados (`git status --short`) y su diff resumido;
> - qué pasos no aplicaron y por qué (por ejemplo, `architecture_doc: none`);
> - cualquier desvío entre el código y el documento de arquitectura que no pudiste resolver.

Pedí una de estas tres respuestas (vocabulario común, ver `conventions.md`):

- **[aprobar]** — se avanza.
- **[ajustar {indicación}]** — aplicá lo indicado, repetí el Paso 8 y volvé a presentar. Si el pedido es sobre el código o los tests, volvé a la fase que corresponda (ver `SKILL.md`, «Volver a una fase anterior»).
- **[rechazar]** — preguntá el motivo y volvé al paso que corresponda.

Cualquier otra respuesta no se interpreta: preguntá cuál de las tres opciones corresponde. Solo **[aprobar]** avanza.

---

## ✅ Checklist de Salida

- [ ] `kit docs {US_ID}` pasó sin errores.
- [ ] El plan no fue modificado.
- [ ] El documento de arquitectura se actualizó solo si la US cambió componentes, dependencias, integraciones o estructura.
- [ ] La entrada del CHANGELOG no incluye métricas.
- [ ] El usuario respondió **[aprobar]**.

Si algún ítem queda sin marcar, no cierres la fase.

---

## Paso 9 🔴 — Cerrar tracking

```bash
.claude/kit track end-phase 8 --approved
```

Informá en una línea: `✅ Fase 8 completa: {N} archivos de documentación actualizados`. Devolvé el control al orquestador (`SKILL.md`), que decide la próxima fase.

---

**Fase anterior:** [Fase 7: Quality Gates](./phase-7-quality-gates.md)
**Siguiente fase:** [Fase 9: Reporte Final](./phase-9-final-report.md)
