# 0008. Cómo se traduce el perfil hexagonal a Java

- **Fecha:** 2026-12-30
- **Estado:** Propuesta

## Contexto

`hexagonal-ddd-bc` del kit base separa el dominio por tipo de pieza (`aggregates/`, `value_objects/`, `ports/`), comprueba las capas con `grep` y prohíbe que un contexto importe a otro. Java ofrece dos controles que Python no tiene: la visibilidad por paquete y ArchUnit, una biblioteca que comprueba dependencias como un test más.

## Decisión

- **Un paquete por agregado:** `{bc}.domain.{agregado}` reúne el agregado, sus entidades, value objects, eventos y puertos. Las entidades hijas no son `public`, así que el compilador impide usarlas sin pasar por el agregado.
- **Las capas las controla `ArquitecturaTest`**, con ArchUnit, en el módulo `bootstrap`, que ve a todos los demás. Corre con los tests unitarios al cerrar cada tarea. `kit tools` falla si el proyecto no lo tiene.
- **Un contexto puede usar la `api` de otro**, solo desde un traductor en `infrastructure/acl`. Los contextos corren en el mismo programa, y sin esa puerta no podrían hablarse. El `domain` ajeno sigue prohibido.
- **El perfil no exige framework.** Spring es de `spring-rest`.

## Consecuencias

- Violar una regla de capas rompe el build, en vez de depender de que alguien corra un `grep`.
- Los paquetes no cambian con la división en módulos. Pasar de una división a otra mueve carpetas, no `import`.
- Dos contextos no pueden usarse mutuamente, porque Maven no admite ciclos entre módulos. El segundo traductor va en `bootstrap`.
- El ejemplo [Reservas](../../examples/reservas-hexagonal/README.md) lo usa con una historia completa y un solo contexto. Falta probar la comunicación entre dos.
