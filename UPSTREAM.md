# Origen de las piezas

El método viene de [claude-dev-kit](https://github.com/vvalotto/claude-dev-kit), v2.0.0, commit `7a18c623`.

| Pieza | Estado | Se adapta en |
| --- | --- | --- |
| `skills/implement-us/` (`SKILL.md`, `artifacts.md`, `conventions.md`, `phases/`) | Adaptado | Hecho |
| `skills/track-*` | Reescritos sobre `kit track` | Hecho |
| `skills/adapt-project/` | Adaptado | Hecho |
| `templates/bdd/scenario.feature`, `templates/planning/`, `templates/reporting/` | Adaptados | Hecho |
| `tracking/` | Portada a `kit track` | Hecho |
| `scripts/validate-setup.py`: `--context`, `--feature`, `--plan`, `--bdd-results`, `--profile` | Portados a `kit context`, `feature`, `plan`, `bdd-results` y `profile` | Hecho |
| `scripts/validate-setup.py`: `--tools` | Rehecho como `kit tools` | Hecho |
| Llamadas a `pytest` de las fases | Rehechas como `kit test unit`, `integration`, `bdd` y `all`; la cobertura de la Fase 4, como `kit coverage` | Hecho |
| `scripts/validate-setup.py`: `--edges` | Rehecho como `kit edges` | Hecho |
| `scripts/validate-setup.py`: `--quality` | Rehecho como `kit quality` | Hecho |
| `scripts/validate-setup.py`: `--docs`, `--report` | Rehechos como `kit docs` y `kit report` | Hecho |
| `install/` | Rehecho como `kit install` | Hecho |
| `scripts/validate-setup.py`: verificación de la instalación | No se porta: `kit install` copia todo o nada | — |
| Perfil y guía `generic-java`; plantillas de tests, de Cucumber y de `pom.xml` | Escritos para Java | Hecho |
| `examples/csv-tool` | Rehecho en Java, con la misma idea | Hecho |
| Perfil y guía `hexagonal-ddd-bc` | Reescritos para Java ([0008](docs/decisiones/0008-perfil-hexagonal.md)) | Hecho |
| Perfil y guía `flask-rest`, y `examples/code/flask-contacts-api` | Reemplazados por `spring-rest` y `examples/contactos-spring` ([0009](docs/decisiones/0009-perfil-spring-rest.md)) | Hecho |
| Perfil y guía `flask-webapp`, y `examples/code/flask-blog-app` | Reemplazados por `spring-webapp` y `examples/reservas-web` ([0010](docs/decisiones/0010-perfil-spring-webapp.md)) | Hecho |
| Perfil y guía `clean-architecture-bc`, y `examples/code/suscripciones-clean-arch` | Reescritos para Java, con `examples/suscripciones-clean` ([0011](docs/decisiones/0011-perfil-clean-architecture.md)) | Hecho |
| Perfil y guía `pyqt-mvc`, y `examples/code/pyqt-calculator` | Reemplazados por `javafx-mvc` y `examples/reservas-escritorio` ([0012](docs/decisiones/0012-perfil-javafx-mvc.md)) | Hecho |

## Qué cambia en `kit track`

Lee los archivos de tracking de claude-dev-kit y guarda los mismos campos. Se comporta distinto en estos casos:

| Caso | claude-dev-kit | `kit track` |
| --- | --- | --- |
| `init` sobre una historia que ya tiene tracking | La pisa sin avisar | Falla; se reemplaza con `--replace` |
| Cerrar una fase o una tarea que no está abierta | Informa éxito, o la vuelve a cerrar | Falla |
| Modificar una historia ya cerrada | La modifica | Falla |
| Cerrar la historia con una fase abierta | No avisa | Avisa qué fases quedan sin medir |
| Cerrar la historia con una pausa activa | La pausa queda abierta | La pausa termina ahí |
| Quién aprobó cada fase | Todas figuran como aprobadas sin el usuario | `end-phase --approved` guarda que la aprobó el usuario |
| Tiempo de una fase que obligó a repetir otras, o con pausas | Incluye el de las otras fases y las pausas | Los reportes muestran solo el propio. El archivo guarda el valor completo, como el kit base |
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
| `kit profile` | Compara cada ruta completa con las carpetas de todos los módulos, y comprueba que cada capa tenga el suyo. El kit base solo mira la parte fija de la ruta |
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
| `kit install` | No escribe las capas en `CLAUDE.md`: están en la guía del perfil |

## Qué cambia en los skills

| Pieza | Diferencia con claude-dev-kit |
| --- | --- |
| Todos | El archivo es `SKILL.md`, con encabezado. Solo se invocan a mano: Claude no los inicia por su cuenta |
| Todos | El encabezado autoriza los comandos `.claude/kit`, así Claude Code no pide permiso en cada paso |
| Aprobaciones | Solo en las fases 1, 2 y 8. El kit base la pide en cada fase y en cada componente ([0007](docs/decisiones/0007-tres-aprobaciones.md)) |
| Perfiles | Cada perfil está completo: no hay un `config.json` base del que tomar lo que falta |
| Fase 0 | Los umbrales y las fuentes del proyecto van en `softwarelimpio.toml`. Comprueba también la división en módulos y los nombres de los tests |
| Fase 0 | Si faltan Maven, JUnit, JaCoCo o Failsafe, propone agregarlos desde una plantilla |
| Fase 2 | El plan ubica cada archivo en su módulo |
| Fase 3 | El rojo se distingue de un error de compilación. Al cerrar cada tarea corre toda la suite unitaria. Las clases que solo se integran no llevan test unitario |
| Fase 4 | `kit coverage` muestra las líneas y ramas sin ejercer. Los archivos que solo se integran se excluyen con `--skip` |
| Fase 5 | Una dependencia hacia una clase que solo guarda datos se justifica con `n/a`. También si el test unitario ya usa las dos clases reales |
| Fase 6 | Hay una sola clase por módulo que ejecuta todos los `.feature` |
| Fase 7 | Solo CodeGuard y JaCoCo; DesignReviewer queda para el final de la iteración |
| Fases 8 y 9 | `kit quality --check` comprueba que la calidad esté aprobada |
| `/adapt-project` | Las dependencias entre paquetes se comprueban con `jdeps`, una herramienta que viene con Java, en lugar de deducirlas de los nombres |
| `/adapt-project` | La división en módulos sale de los `pom.xml`. El perfil se activa con `kit install`, sin escribir `config.json` a mano |
| `/adapt-project` | Si un perfil del kit alcanza, lo dice y no crea otro |

## Cómo revisar qué cambió en el origen

Desde una copia de claude-dev-kit:

```bash
git fetch origin
git diff 7a18c623 origin/main -- skills templates scripts tracking install
```

Al traer un cambio, actualizá el commit de este archivo.
