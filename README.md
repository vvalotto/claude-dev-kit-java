# Claude Dev Kit para Java

Framework para desarrollo asistido con Claude Code en proyectos Java: lleva una historia de usuario de punta a punta, con BDD, tests y control de calidad. Es la versión Java de [claude-dev-kit](https://github.com/vvalotto/claude-dev-kit).

> **Estado:** en construcción, hito 1 de 6. Todavía no se puede usar en un proyecto. La primera versión utilizable será la v0.1.

## Qué hay hoy

| Carpeta | Contenido |
| --- | --- |
| `src/` | Programa `kit`, que va a instalar, medir y verificar. Por ahora mide el tiempo de cada historia, verifica su contexto, sus escenarios y su plan, corre los tests con Maven, controla la calidad y la documentación, y genera el reporte final. El instalador ya está, pero falta el primer perfil (hito 2) |
| `skills/`, `templates/` | Copias del kit base, sin adaptar a Java. Ver [UPSTREAM.md](UPSTREAM.md) |
| `docs/decisiones/` | [Registro de decisiones](docs/decisiones/README.md) |

## Cómo compilar

Hace falta Java 21 o posterior. Maven se descarga solo.

```bash
./mvnw verify
java -jar target/kit.jar --help
```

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
