# 0005. Primero un perfil sin framework, después los demás

- **Fecha:** 2026-12-29
- **Estado:** Propuesta

## Contexto

El kit base tiene siete perfiles. Escribirlos todos antes de usar uno acumularía errores del método en siete lugares.

## Decisión

| Versión | Perfiles |
| --- | --- |
| v0.1 | `generic-java` |
| v0.2 | `hexagonal-ddd-bc`, `spring-rest` |
| v0.3 | `clean-architecture-bc`, `spring-webapp`, `javafx-mvc` |

Los perfiles con Spring usan Spring Boot 4.2 como referencia.

## Consecuencias

- Las diez fases se prueban con dos historias reales antes de sumar un framework.
- `fastapi-rest` y `flask-rest` se unen en `spring-rest`.
- Los proyectos en Spring Boot 3 necesitan un perfil adaptado.
