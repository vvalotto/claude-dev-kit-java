# 0003. Java 21 y Maven

- **Fecha:** 2026-12-29
- **Estado:** Propuesta

## Contexto

El kit necesita una versión mínima de Java y una forma conocida de compilar y probar los proyectos que lo usan. Java 21 y 25 son versiones con soporte extendido.

## Decisión

- Java 21 es el mínimo; la integración continua prueba también con 25.
- La v1.0 trabaja con proyectos Maven, de uno o de varios módulos ([0006](0006-proyectos-multimodulo.md)). Gradle se evalúa después.
- Este repositorio y los ejemplos incluyen Maven Wrapper.

## Consecuencias

- Los perfiles pueden usar `record`, tipos sellados y *pattern matching*.
- Quedan afuera los proyectos en Java 8, 11 y 17.
- No hace falta instalar Maven.
