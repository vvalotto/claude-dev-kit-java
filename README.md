# Claude Dev Kit para Java

Framework para desarrollo asistido con Claude Code en proyectos Java: lleva una historia de usuario de punta a punta, con BDD, tests y control de calidad. Es la versión Java de [claude-dev-kit](https://github.com/vvalotto/claude-dev-kit).

> **Estado:** en construcción, hito 4 de 6. Tres historias ya pasaron por las diez fases en [`examples/csv-tool`](examples/csv-tool/README.md), dos de ellas en sesiones reales de Claude Code. Una cuarta, en [`examples/reservas-hexagonal`](examples/reservas-hexagonal/README.md), prueba el perfil hexagonal, y [`examples/contactos-spring`](examples/contactos-spring/README.md), el de API web con Spring: se puede usar desde el navegador.

## Qué hay hoy

| Carpeta | Contenido |
| --- | --- |
| `src/` | Programa `kit`: instala, mide el tiempo, corre los tests con Maven, verifica cada fase y genera el reporte final |
| `skills/implement-us/` | Las diez fases y tres perfiles con su guía de diseño: `generic-java`, `hexagonal-ddd-bc` y `spring-rest` |
| `skills/track-*` | Pausar, reanudar y ver el tiempo de cada historia |
| `skills/adapt-project/` | Copia del kit base, sin adaptar. No se instala. Ver [UPSTREAM.md](UPSTREAM.md) |
| `templates/` | Plantillas de escenarios, tests, reglas de capas, plan, reporte y `pom.xml` |
| `examples/csv-tool/` | Ejemplo de `generic-java`, con los artefactos que dejó cada fase |
| `examples/reservas-hexagonal/` | Ejemplo de `hexagonal-ddd-bc`: varios módulos, con las capas controladas por un test |
| `examples/contactos-spring/` | Ejemplo de `spring-rest`: una API con base de datos y una página para probarla |
| `docs/hallazgos.md` | [Qué falló al usar el kit y qué se corrigió](docs/hallazgos.md) |
| `docs/decisiones/` | [Registro de decisiones](docs/decisiones/README.md) |

## Cómo compilar

Hace falta Java 21 o posterior. Maven se descarga solo.

```bash
./mvnw verify
java -jar target/kit.jar --help
```

## Cómo probarlo en un proyecto

Desde la raíz del proyecto, con la ruta donde compilaste el kit:

```bash
java -jar ruta/a/claude-dev-kit-java/target/kit.jar install
```

Después, en Claude Code: `/implement-us US-001`. La Fase 0 revisa el `pom.xml` y propone lo que falte.

## Hitos

| Hito | Resultado |
| --- | --- |
| 0 | Repositorio, decisiones e integración continua |
| 1 | Programa `kit` completo |
| 2 | Fases, templates y perfil `generic-java` |
| 3 | Primera historia completa: **v0.1** |
| 4 | Perfiles `hexagonal-ddd-bc` y `spring-rest`: **v0.2** |
| 5 | Perfiles restantes y `/adapt-project`: **v0.3** |
| 6 | Documentación y publicación: **v1.0** |

## Licencia

[MIT](LICENSE)
