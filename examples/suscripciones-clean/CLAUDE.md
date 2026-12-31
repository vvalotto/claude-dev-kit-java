# CLAUDE.md

Orientación para Claude Code en este proyecto.

## Proyecto

- **Perfil:** Clean Architecture por contexto (`clean-architecture-bc`)
- **Arquitectura:** clean-architecture
- **División en módulos:** Un módulo por contexto y capa

## Claude Dev Kit

Instalado en `.claude/`. La configuración está en `.claude/config.json`.

- `/implement-us`: implementa una historia de usuario
- `/track-status`, `/track-pause`, `/track-resume`: tiempo de la historia en curso
- `/track-report`, `/track-history`: reportes de tiempo
- `.claude/kit --help`: comandos que usan los skills
