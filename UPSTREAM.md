# Origen de las piezas

El método viene de [claude-dev-kit](https://github.com/vvalotto/claude-dev-kit), v2.0.0, commit `7a18c623`.

Las piezas importadas son **copias sin adaptar**: todavía llaman a Python y a `pytest`, y no se pueden usar en un proyecto Java.

| Pieza | Estado | Se adapta en |
| --- | --- | --- |
| `skills/implement-us/` (`skill.md`, `artifacts.md`, `conventions.md`, `phases/`) | Copia sin adaptar | Hito 2 |
| `skills/track-*` | Copia sin adaptar | Hito 2 |
| `skills/adapt-project/` | Copia sin adaptar | Hito 5 |
| `templates/bdd/scenario.feature`, `templates/planning/`, `templates/reporting/` | Copia sin adaptar | Hito 2 |
| `scripts/validate-setup.py`, `tracking/`, `install/` | No se copian; se portan a `kit.jar` | Hito 1 |
| Perfiles, guías, templates de tests y ejemplos | No se copian; se escriben para Java | Hitos 2 a 5 |

## Cómo revisar qué cambió en el origen

Desde una copia de claude-dev-kit:

```bash
git fetch origin
git diff 7a18c623 origin/main -- skills templates scripts tracking install
```

Al traer un cambio, actualizá el commit de este archivo.
