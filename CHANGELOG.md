# Cambios

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [Sin publicar]

### Agregado

- **Perfil `spring-webapp`:** páginas web con Spring Boot y Thymeleaf (`examples/reservas-web`).
- **Perfil `clean-architecture-bc`:** Clean Architecture por contexto, con un módulo por capa (`examples/suscripciones-clean`). La guía lo compara con `hexagonal-ddd-bc`.
- **Perfil `javafx-mvc`:** aplicaciones de escritorio con JavaFX, con tests que usan la ventana sin necesitar una pantalla (`examples/reservas-escritorio`).
- **`/adapt-project`:** crea un perfil propio para un proyecto que ya existe, a partir de sus módulos, sus paquetes y las dependencias que muestra el código compilado.
- `kit profile` avisa qué rutas del perfil no coinciden con ninguna carpeta del proyecto.
- La guía `hexagonal-ddd-bc` explica cómo distinguir lo nuevo de lo ya guardado.
- `kit track end` avisa si alguna fase quedó sin cerrar.

### Corregido

- La Fase 5 ya no corre los escenarios de la historia, que todavía no tienen pasos.

## [0.2.0] - 2026-12-30

Primera versión publicada. Reúne los hitos 0 a 4 del plan.

### Agregado

- **`/implement-us`:** lleva una historia de usuario por diez fases, de los escenarios al reporte. El usuario aprueba tres veces: los escenarios, el plan y la documentación.
- **Tres perfiles,** cada uno con su guía de diseño y un ejemplo:
  - `generic-java`: Java sin framework (`examples/csv-tool`).
  - `hexagonal-ddd-bc`: DDD y arquitectura hexagonal en varios módulos (`examples/reservas-hexagonal`).
  - `spring-rest`: API web con Spring Boot y Swagger UI (`examples/contactos-spring`).
- **Control de las capas:** en los perfiles `hexagonal-ddd-bc` y `spring-rest`, violar una regla de arquitectura rompe la compilación.
- **Control de calidad** con CodeGuard, de Software Limpio para Java, y cobertura con JaCoCo.
- **Tests con una base PostgreSQL real, sin Docker.**
- **`/track-*`:** tiempo de cada historia y de cada fase.

### Limitaciones

- `/adapt-project` todavía no está adaptado a Java, y no se instala.
- Faltan los perfiles `clean-architecture-bc`, `spring-webapp` y `javafx-mvc`.
