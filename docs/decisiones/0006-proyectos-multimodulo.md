# 0006. El kit trabaja con proyectos de varios módulos

- **Fecha:** 2026-12-29
- **Estado:** Aceptada

## Contexto

Un proyecto con DDD y arquitectura hexagonal se organiza en varios módulos Maven: un `pom.xml` general y uno por parte. Dejarlos fuera de la v1.0 dejaba afuera el caso principal del kit.

## Decisión

- La v1.0 trabaja con proyectos de uno o de varios módulos. Los comandos de `kit.jar` lo contemplan desde el primero que se escribe.
- El módulo de un archivo es el de la carpeta con `pom.xml` más cercana hacia arriba. El plan de la historia usa rutas desde la raíz del proyecto.
- `generic-java` funciona con uno o varios módulos. `hexagonal-ddd-bc` genera un proyecto de varios.
- La división en módulos se elige por proyecto y no queda fija en el kit:
  1. El perfil define qué divisiones admite, cuál sugiere y qué carpeta le toca a cada tipo de componente en cada una.
  2. `kit install` pregunta cuál usar y la guarda en `.claude/config.json`. En un proyecto existente, `/adapt-project` la deduce de los `pom.xml`.
  3. `/implement-us` no decide la división: la Fase 0 comprueba que lo configurado coincida con los `pom.xml` y la Fase 2 arma las rutas del plan con ella.
  4. Si una historia necesita un *bounded context* nuevo, el plan de la Fase 2 incluye crear sus módulos según la división elegida, y el usuario lo aprueba con el plan.

`hexagonal-ddd-bc` admite dos divisiones, además de los módulos `shared` y `bootstrap`:

| División | Módulos | Quién controla las capas |
| --- | --- | --- |
| Por *bounded context* (sugerida) | Uno por contexto; las capas son paquetes | ArchUnit |
| Por contexto y capa | Uno por capa dentro de cada contexto | El compilador, en parte, y ArchUnit |

## Consecuencias

Una prueba con tres módulos mostró qué tiene que resolver el kit:

- Correr un test de un módulo exige compilar antes los módulos de los que depende (`-pl <módulo> -am`) y agregar `-Dsurefire.failIfNoSpecifiedTests=false`. Sin esa opción, Maven falla en el primer módulo que no contiene el test.
- El reporte de JaCoCo de un módulo no cuenta lo que cubren los tests de otro. `kit quality` hace que todos los módulos anoten en el mismo archivo, así no hace falta un reporte agregado.
- Un módulo ve también lo que usan sus dependencias. Por eso, aun con un módulo por capa, el compilador deja que `api` use `domain`: esa regla la controla ArchUnit.
- `jdeps` no sabe en qué módulo está cada clase. `kit edges` la ubica por su archivo fuente.
- Usar una clase de un módulo que no se declaró como dependencia no compila.
- Cambiar la división con el proyecto en marcha obliga a mover código: es una tarea propia y no parte de una historia.
- Cada división que se agrega a un perfil necesita su ejemplo de prueba.
