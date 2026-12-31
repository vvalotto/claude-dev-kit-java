# Claude Dev Kit para Java

Framework para desarrollo asistido con Claude Code en proyectos Java: lleva una historia de usuario de punta a punta, con BDD, tests y control de calidad. Es la versión Java de [claude-dev-kit](https://github.com/vvalotto/claude-dev-kit).

> **Estado:** v1.0, completa. Todavía no la probó alguien que no conozca el kit; está [pendiente](CHANGELOG.md). Tres historias ya pasaron por las diez fases en [`examples/csv-tool`](examples/csv-tool/README.md), dos de ellas en sesiones reales de Claude Code. Una cuarta, en [`examples/reservas-hexagonal`](examples/reservas-hexagonal/README.md), prueba el perfil hexagonal; [`examples/contactos-spring`](examples/contactos-spring/README.md), el de API web, y [`examples/reservas-web`](examples/reservas-web/README.md), el de páginas web. [`examples/suscripciones-clean`](examples/suscripciones-clean/README.md) prueba el de Clean Architecture, y [`examples/reservas-escritorio`](examples/reservas-escritorio/README.md), el de escritorio.

**Para empezar: [guía de usuario](docs/guia/README.md).** Instalación, primera historia paso a paso y un tutorial por perfil.

## Qué hay hoy

| Carpeta | Contenido |
| --- | --- |
| `src/` | Programa `kit`: instala, mide el tiempo, corre los tests con Maven, verifica cada fase y genera el reporte final |
| `skills/implement-us/` | Las diez fases y seis perfiles con su guía de diseño: `generic-java`, `hexagonal-ddd-bc`, `clean-architecture-bc`, `spring-rest`, `spring-webapp` y `javafx-mvc` |
| `skills/track-*` | Pausar, reanudar y ver el tiempo de cada historia |
| `skills/adapt-project/` | Crea un perfil propio para un proyecto que ya existe y no se parece a ninguno del kit |
| `templates/` | Plantillas de escenarios, tests, reglas de capas, plan, reporte y `pom.xml` |
| `examples/csv-tool/` | Ejemplo de `generic-java`, con los artefactos que dejó cada fase |
| `examples/reservas-hexagonal/` | Ejemplo de `hexagonal-ddd-bc`: varios módulos, con las capas controladas por un test |
| `examples/contactos-spring/` | Ejemplo de `spring-rest`: una API con base de datos y una página para probarla |
| `examples/suscripciones-clean/` | Ejemplo de `clean-architecture-bc`: una API con un módulo por capa |
| `examples/reservas-web/` | Ejemplo de `spring-webapp`: páginas para reservar, con las reglas del ejemplo hexagonal |
| `examples/reservas-escritorio/` | Ejemplo de `javafx-mvc`: las mismas reservas desde una ventana |
| `docs/guia/` | [Guía de usuario](docs/guia/README.md) |
| `docs/hallazgos.md` | [Qué falló al usar el kit y qué se corrigió](docs/hallazgos.md) |
| `CHANGELOG.md` | [Qué trae cada versión](CHANGELOG.md) |
| `docs/decisiones/` | [Registro de decisiones](docs/decisiones/README.md) |

## Cómo compilar

Hace falta Java 21 o posterior. Maven se descarga solo.

```bash
./mvnw verify
java -jar target/kit.jar --help
```

## Cómo probarlo en un proyecto

Descargá `kit.jar` de la [última versión](https://github.com/vvalotto/claude-dev-kit-java/releases/latest). Desde la raíz del proyecto, con la ruta donde lo guardaste:

```bash
java -jar ruta/a/kit.jar install
```

Después, en Claude Code: `/implement-us US-001`. La Fase 0 revisa el `pom.xml` y propone lo que falte.

Si el proyecto ya existe y ningún perfil lo describe, instalá el más parecido y corré antes `/adapt-project`: estudia el código, pregunta lo que no puede deducir y crea un perfil para ese proyecto. No cambia el código.

## Hitos

| Hito | Resultado |
| --- | --- |
| 0 | Repositorio, decisiones e integración continua |
| 1 | Programa `kit` completo |
| 2 | Fases, templates y perfil `generic-java` |
| 3 | Primera historia completa |
| 4 | Perfiles `hexagonal-ddd-bc` y `spring-rest`: **v0.2** |
| 5 | Perfiles restantes y `/adapt-project`: **v0.3** |
| 6 | Documentación y publicación: **v1.0** |

## Licencia

[MIT](LICENSE). Las bibliotecas que incluye `kit.jar` y sus licencias están en [TERCEROS.md](TERCEROS.md).
