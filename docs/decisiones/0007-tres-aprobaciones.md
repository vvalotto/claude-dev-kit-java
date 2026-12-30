# 0007. El usuario aprueba tres veces por historia

- **Fecha:** 2026-12-30
- **Estado:** Aceptada

## Contexto

El método base pide una aprobación por fase y, en la Fase 3, una por componente. En la primera historia hecha en una sesión real de Claude Code, con cuatro tareas, eso resultó incómodo: el usuario confirmaba muchas veces lo que los comandos del kit ya habían comprobado.

## Decisión

El usuario aprueba los **escenarios BDD** (Fase 1), el **plan** (Fase 2) y la **documentación** (Fase 8). Las demás fases informan su resultado y siguen solas si pasan sus verificaciones.

Se detienen a consultar solo si hay que apartarse del plan aprobado, si la calidad no alcanza y no se pudo corregir, si un criterio se comprueba a mano o si algo sigue fallando después de dos intentos.

## Consecuencias

- El plan pesa más: es la última revisión antes de escribir el código.
- El código se revisa al final, no componente por componente. Por eso la Fase 8 presenta un resumen de todo lo hecho desde el plan. Un cambio pedido ahí puede obligar a repetir fases.
- Las verificaciones de cada fase no cambian.
- `kit track end-phase --approved` deja registrado qué fases aprobó el usuario.
