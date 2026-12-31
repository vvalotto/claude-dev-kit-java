# 0013. El kit se instala en cada proyecto, no como plugin de Claude Code

- **Fecha:** 2026-12-31
- **Estado:** Propuesta

## Contexto

Claude Code admite plugins: paquetes que se instalan una vez, desde un catálogo, y agregan comandos en todos los proyectos. La versión 1.0 podía distribuirse así, en lugar de con `kit.jar install`. Se leyó la documentación vigente y se armó un plugin de prueba, que se validó y se instaló con Claude Code 2.1.358.

Había tres opciones:

| Opción | A favor | En contra |
| --- | --- | --- |
| **`kit.jar`, como hoy** | La versión y el perfil quedan en el repositorio del proyecto | Hay que descargar un archivo y ejecutar un comando |
| **Todo el kit como plugin** | Se instala y se actualiza desde Claude Code | Cambia cómo trabaja el kit (ver abajo) |
| **Un plugin que solo ejecuta el instalador** | Evita la descarga; el proyecto queda igual que hoy | Otro paquete para publicar y mantener en la misma versión |

Todo el kit como plugin choca con cuatro cosas:

- **La versión pasa a ser de cada persona.** Dos integrantes del mismo proyecto pueden trabajar con fases distintas sin saberlo. Hoy las fases están en el repositorio y Git muestra cuándo cambiaron.
- **Los perfiles propios quedan sin lugar.** `/adapt-project` los guarda junto a los del kit. La carpeta de un plugin se reemplaza en cada actualización.
- **Las fases llaman a `.claude/kit`** en más de cien lugares. La ruta del plugin solo se conoce en las instrucciones que Claude Code carga como comando, no en los archivos de fase que se leen después ni en la terminal.
- **Los comandos cambian de nombre:** `/implement-us` pasaría a `/nombre-del-plugin:implement-us`.

Además, el nombre no puede ser `claude-dev-kit-java`: los que empiezan con `claude-` están reservados y la validación los rechaza.

## Decisión

- **La versión 1.0 se distribuye con `kit.jar`.** Las instrucciones que guían el trabajo se guardan y se revisan con el proyecto, como su código.
- **El plugin que solo instala queda para después,** si en el uso real la instalación resulta un obstáculo. Se probó la parte técnica: el `kit.jar` que viaja en el plugin instala el kit completo.

## Consecuencias

- Quien empieza descarga `kit.jar` a mano. La guía de instalación lo explica.
- Cada proyecto se actualiza por separado, cuando su equipo lo decide.
- Falta probar el plugin instalador dentro de una sesión de Claude Code. Hay que hacerlo antes de publicarlo.
