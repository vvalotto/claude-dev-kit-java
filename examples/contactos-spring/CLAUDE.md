# CLAUDE.md

Orientación para Claude Code en este proyecto.

## Proyecto

- **Perfil:** API REST con Spring (`spring-rest`)
- **Arquitectura:** layered
- **División en módulos:** la que indican los `pom.xml`

## Claude Dev Kit

Instalado en `.claude/`. La configuración está en `.claude/config.json`.

- `/implement-us`: implementa una historia de usuario
- `/track-status`, `/track-pause`, `/track-resume`: tiempo de la historia en curso
- `/track-report`, `/track-history`: reportes de tiempo
- `.claude/kit --help`: comandos que usan los skills
