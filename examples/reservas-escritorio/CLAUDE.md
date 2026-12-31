# CLAUDE.md

Orientación para Claude Code en este proyecto.

## Proyecto

- **Perfil:** Aplicación de escritorio con JavaFX (`javafx-mvc`)
- **Arquitectura:** mvc
- **División en módulos:** la que indican los `pom.xml`

## Claude Dev Kit

Instalado en `.claude/`. La configuración está en `.claude/config.json`.

- `/implement-us`: implementa una historia de usuario
- `/adapt-project`: crea un perfil propio si ninguno describe el proyecto
- `/track-status`, `/track-pause`, `/track-resume`: tiempo de la historia en curso
- `/track-report`, `/track-history`: reportes de tiempo
- `.claude/kit --help`: comandos que usan los skills
