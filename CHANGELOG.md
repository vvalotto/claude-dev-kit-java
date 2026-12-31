# Cambios

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [Sin publicar]

## [1.0.0] - 2026-12-31

Primera versión completa: el kit instala, guía y verifica una historia de usuario de punta a punta, con seis perfiles y una guía de usuario.

Para actualizar un proyecto que ya usa el kit, ejecutá `java -jar ruta/a/kit.jar install` en su raíz, con el `kit.jar` nuevo.

### Agregado

- **[Guía de usuario](docs/guia/README.md):** instalación, primera historia paso a paso, uso diario, problemas frecuentes y un tutorial por perfil.
- **Ajustes personales:** `.claude/kit-local.md` cambia cómo trabaja el kit en la copia de una persona, sin subirse a Git ni bajar la exigencia del proyecto.
- `install` crea `.claude/.gitignore`, para que los programas y los ajustes personales no se suban.
- `kit tools` avisa si alguien modificó archivos del kit en su copia.

### Corregido

- `install` ofrece primero el perfil más simple, `generic-java`. Antes, tocar Enter elegía `clean-architecture-bc`.
- En un proyecto recién clonado, `.claude/kit` explica cómo instalar el programa que falta, en lugar de mostrar un error de Java.
- Quien clona un proyecto e instala el kit ya no genera un cambio en `config.json`.
- `install` avisa si el proyecto usa otra versión del kit. Antes decía que alguien había modificado los archivos.

### Limitaciones

- Falta la prueba con una persona que no conozca el kit y complete una historia solo con la guía.
- Los tutoriales por perfil se comprobaron comando por comando, no en una sesión completa de Claude Code.
- `/adapt-project` todavía no se probó en una conversación con el autor del proyecto.
- El perfil `javafx-mvc` no se probó con una historia completa en `/implement-us`.
- No hay un ejemplo con dos contextos que se comuniquen entre sí.
- Funciona con Maven, no con Gradle. En Windows no se probó.

## [0.3.0] - 2026-12-31

Completa los perfiles: ya son seis. Reúne el hito 5 del plan.

Para actualizar un proyecto que ya usa el kit, ejecutá `java -jar ruta/a/kit.jar install` en su raíz, con el `kit.jar` nuevo.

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

### Limitaciones

- `/adapt-project` se probó en dos proyectos existentes, pero todavía no en una conversación con su autor.
- El perfil `javafx-mvc` se probó con un ejemplo cuyo código se escribió antes de recorrer las fases. El de `clean-architecture-bc` recorrió las fases sin una persona que aprobara.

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
