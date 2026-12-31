# Guía de usuario

El kit lleva una historia de usuario de punta a punta con Claude Code: escenarios, plan, código, tests, control de calidad, documentación y reporte. Vos decidís qué se hace y aprobás en tres momentos; el kit comprueba cada paso con comandos, no con la opinión de Claude.

## Por dónde empezar

1. [Instalación](instalacion.md): qué hace falta y cómo instalar el kit en un proyecto.
2. [Primera historia](primera-historia.md): un ejemplo chico, de la carpeta vacía al programa funcionando.
3. El tutorial del perfil que vayas a usar, en la tabla de abajo.

Para consultar después:

- [Uso diario](uso-diario.md): fases, aprobaciones, calidad, tiempos y trabajo en equipo.
- [Problemas frecuentes](problemas.md).

## Qué perfil elegir

Un perfil le dice al kit cómo se organiza el código. Se elige al instalar.

| Si querés hacer… | Perfil | Tutorial |
| --- | --- | --- |
| Una herramienta de línea de comandos o una biblioteca | `generic-java` | [Java genérico](perfiles/generic-java.md) |
| Una API web con base de datos | `spring-rest` | [API REST con Spring](perfiles/spring-rest.md) |
| Un sitio con páginas | `spring-webapp` | [Páginas web con Spring](perfiles/spring-webapp.md) |
| Una aplicación de escritorio | `javafx-mvc` | [Escritorio con JavaFX](perfiles/javafx-mvc.md) |
| Un sistema con reglas de negocio difíciles, en varios contextos | `hexagonal-ddd-bc` | [Hexagonal con DDD](perfiles/hexagonal-ddd-bc.md) |
| Un sistema con muchos canales y servicios externos que cambian | `clean-architecture-bc` | [Clean Architecture](perfiles/clean-architecture-bc.md) |

Si dudás, elegí `generic-java`: es el más simple. Los dos últimos piden más piezas por historia, y solo se justifican si el sistema va a crecer.

**¿El proyecto ya existe?** Si se parece a un perfil, usalo. Si no, instalá el más parecido y corré `/adapt-project`, que estudia tu código y crea un perfil propio. Está explicado en [Instalación](instalacion.md#en-un-proyecto-que-ya-existe).
