# 0011. Cómo se traduce el perfil de Clean Architecture a Java

- **Fecha:** 2026-12-31
- **Estado:** Propuesta

## Contexto

`clean-architecture-bc` del kit base organiza cada contexto en `entities`, `use_cases`, `interface_adapters` y `frameworks`. Su guía tiene una contradicción: prohíbe que los adaptadores usen las entities, pero el puerto de notificaciones del ejemplo recibe una. Además, se parece mucho a `hexagonal-ddd-bc`, y hay que decir cuándo conviene cada uno.

## Decisión

- **Las capas se llaman `entities`, `usecases`, `adapters` y `frameworks`.** Los paquetes de Java no llevan guion bajo.
- **Los puertos son del caso de uso,** no del dominio. Es la diferencia principal con el perfil hexagonal, y la guía compara los dos.
- **Un puerto hacia un servicio externo recibe datos simples; uno de persistencia, entities.** Así se resuelve la contradicción: lo primero lo implementa `adapters`, que no las ve; lo segundo, `frameworks`.
- **Las dos capas internas son Java puro.** `ArquitecturaTest` lo comprueba también en los casos de uso, que en el kit base solo tenían prohibidos dos frameworks.
- **La división sugerida es un módulo por contexto y capa.** Con ella, la regla de dependencia la comprueba el compilador. También se puede usar un módulo por contexto.
- **Un contexto usa a otro por sus casos de uso,** desde un gateway.
- **El perfil no exige framework.** El ejemplo usa Spring Boot, solo en `frameworks` y `bootstrap`.

## Consecuencias

- Hay más piezas que en los otros perfiles: cada operación pasa por router, controller y caso de uso. Para una API chica conviene `spring-rest`.
- Los casos de uso no abren transacciones, porque eso es de un framework. Cada método del repositorio tiene la suya, y lo que depende de lo guardado se asegura al guardar.
