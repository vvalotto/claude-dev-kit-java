# 0001. El método viene de claude-dev-kit, en un repositorio aparte

- **Fecha:** 2026-12-29
- **Estado:** Aceptada

## Contexto

[claude-dev-kit](https://github.com/vvalotto/claude-dev-kit) lleva una historia de usuario por diez fases en proyectos Python. Sus reglas no dependen del lenguaje, pero las fases llaman directo a `pytest`, `pylint` y `pyproject.toml`.

## Decisión

La versión Java vive en su propio repositorio. Las piezas del método se copian sin cambios y se adaptan después, para que cada adaptación se vea como una diferencia. [UPSTREAM.md](../../UPSTREAM.md) anota el commit de origen y el estado de cada pieza.

## Consecuencias

- Cada kit evoluciona sin romper al otro.
- Una mejora del método puede tener que hacerse dos veces. En cada versión se revisan las diferencias con el origen.
- Un núcleo común se evalúa después de la v1.0, si mantener los dos resulta costoso.
