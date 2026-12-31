# 0014. El kit es del equipo; cada persona ajusta el suyo en un archivo que no se sube

- **Fecha:** 2026-12-31
- **Estado:** Propuesta

## Contexto

En un proyecto con varios desarrolladores, todos usan el mismo kit. Cada uno quiere además adaptar algo en su copia sin que llegue al resto. Hasta ahora, la única forma era editar los archivos del kit: Git los muestra como cambios, se pueden subir por error y la actualización siguiente se detiene.

Claude Code tiene `CLAUDE.local.md`, un archivo para instrucciones personales. Se carga en todas las conversaciones, no solo en las del kit, y cada persona tiene que acordarse de excluirlo de Git.

## Decisión

- **Lo personal va en `.claude/kit-local.md`,** en lenguaje común. Las fases lo leen antes de empezar y al retomar una historia.
- **El instalador lo deja fuera de Git** con `.claude/.gitignore`, sin que nadie tenga que acordarse. Actualizar el kit no lo toca.
- **Puede cambiar la forma de trabajar y no el resultado.** Admite explicaciones, detenciones de más, datos de la máquina y pasos propios. No quita aprobaciones, no saltea fases ni tests y no cambia límites, perfil, nombres ni rutas. Lo que se sube tiene que valer para cualquiera del equipo.
- **Si un ajuste choca con el proyecto, vale el proyecto,** y Claude lo avisa en una línea.
- **`kit tools` avisa si alguien modificó los archivos del kit** en su copia. No lo impide.

## Consecuencias

- Los límites del archivo personal son instrucciones para Claude, no un control automático. El control son los tests y la calidad en la integración continua.
- Quien quiera cambiar una fase para todos lo propone como cualquier cambio del proyecto.
- `CLAUDE.local.md` sigue disponible para lo que no tiene que ver con el kit.
