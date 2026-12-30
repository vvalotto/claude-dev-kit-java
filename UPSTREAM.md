# Origen de las piezas

El método viene de [claude-dev-kit](https://github.com/vvalotto/claude-dev-kit), v2.0.0, commit `7a18c623`.

Las piezas importadas son **copias sin adaptar**: todavía llaman a Python y a `pytest`, y no se pueden usar en un proyecto Java.

| Pieza | Estado | Se adapta en |
| --- | --- | --- |
| `skills/implement-us/` (`skill.md`, `artifacts.md`, `conventions.md`, `phases/`) | Copia sin adaptar | Hito 2 |
| `skills/track-*` | Copia sin adaptar | Hito 2 |
| `skills/adapt-project/` | Copia sin adaptar | Hito 5 |
| `templates/bdd/scenario.feature`, `templates/planning/`, `templates/reporting/` | Copia sin adaptar | Hito 2 |
| `tracking/` | Portada a `kit track` | Hecho |
| `scripts/validate-setup.py`: `--context`, `--feature`, `--plan`, `--bdd-results`, `--profile` | Portados a `kit context`, `feature`, `plan`, `bdd-results` y `profile` | Hecho |
| `scripts/validate-setup.py`: `--tools` | Rehecho como `kit tools` | Hecho |
| Llamadas a `pytest` de las fases | Rehechas como `kit test unit`, `integration`, `bdd` y `all`; las fases se adaptan después | Hecho |
| `scripts/validate-setup.py`: `--edges` | Rehecho como `kit edges` | Hecho |
| `scripts/validate-setup.py`: `--quality` | Rehecho como `kit quality` | Hecho |
| `scripts/validate-setup.py`: `--docs`, `--report` | Rehechos como `kit docs` y `kit report` | Hecho |
| `install/` | Rehecho como `kit install` | Hecho |
| `scripts/validate-setup.py`: verificación de la instalación | No se porta: `kit install` copia todo o nada | — |
| Perfiles, guías, templates de tests y ejemplos | No se copian; se escriben para Java | Hitos 2 a 5 |

## Qué cambia en `kit track`

Lee los archivos de tracking de claude-dev-kit y guarda los mismos campos. Se comporta distinto en estos casos:

| Caso | claude-dev-kit | `kit track` |
| --- | --- | --- |
| `init` sobre una historia que ya tiene tracking | La pisa sin avisar | Falla; se reemplaza con `--replace` |
| Cerrar una fase o una tarea que no está abierta | Informa éxito, o la vuelve a cerrar | Falla |
| Modificar una historia ya cerrada | La modifica | Falla |
| Cerrar la historia con una pausa activa | La pausa queda abierta | La pausa termina ahí |
| Orden del historial | Por fecha del archivo | Por fecha de inicio |

`tracking/commands.py` no se portó: los skills no lo usan, y al pausar guardaba el archivo sin las fases anteriores.

## Qué cambia en las verificaciones

| Comando | Diferencia con claude-dev-kit |
| --- | --- |
| `kit feature`, `kit bdd-results` | Buscan el `.feature` en `src/test/resources/features/` de cualquier módulo |
| `kit feature` | Acepta etiquetas (`@lento`), ignora el texto entre comillas triples y rechaza sinónimos como `Example:` y `Rule:` |
| `kit bdd-results` | Compara por título y nombre del escenario, no solo por número de criterio. Falla si un escenario pasó sin ejecutar pasos |
| `kit context` | No pide la clave `codeguard`: en Java es un requisito |
| `kit edges` | Lee las clases compiladas con `jdeps`, no los `import`: incluye las clases del mismo paquete. No ve las constantes ni llamadas como `LocalDate.now()`, que es un método de una clase sin efectos |
| `kit edges --check` | Exige las rutas entre acentos graves en la fila |
| `kit quality` | CodeGuard es obligatorio, sin herramienta de respaldo. Rechaza también si CodeGuard no analizó todos los archivos o si falla un test |
| `kit quality` | Las métricas para `--accept` son `codeguard`, `cc` y `cobertura`. El informe no tiene `fallback`, `pylint` ni `mi_promedio` |
| `kit quality` | La cobertura mínima va en `softwarelimpio.toml`, sección `[claude-dev-kit]`, clave `min_coverage` |
| `kit profile` | Las métricas del perfil son complejidad y cobertura; no hay `pylint` ni índice de mantenibilidad |

## Qué cambia al documentar e instalar

| Comando | Diferencia con claude-dev-kit |
| --- | --- |
| `kit docs` | El Javadoc lo revisa CodeGuard. Los getters, setters y métodos con `@Override` no lo necesitan |
| `kit report` | La cantidad de tests sale del informe de calidad: es la de la corrida que se aprobó |
| `kit install` | Se instala desde `kit.jar`, sin copiar el repositorio. Descarga CodeGuard y comprueba su huella |
| `kit install` | Pregunta también la división en módulos, si el perfil define más de una (`module_layouts`) |
| `kit install` | Al actualizar conserva el tracking, los perfiles y skills propios, y las claves propias de `config.json`. Si alguien modificó un archivo del kit, no cambia nada salvo con `--force` |
| `kit install` | Crea el lanzador `.claude/kit`, que fija UTF-8. Es el que van a usar los skills |
| `kit install` | Todavía no escribe las capas en `CLAUDE.md`: se agrega con el perfil hexagonal |

## Cómo revisar qué cambió en el origen

Desde una copia de claude-dev-kit:

```bash
git fetch origin
git diff 7a18c623 origin/main -- skills templates scripts tracking install
```

Al traer un cambio, actualizá el commit de este archivo.
