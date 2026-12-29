# 0006. El kit trabaja con proyectos de varios módulos

- **Fecha:** 2026-12-29
- **Estado:** Aceptada; la forma de dividir los módulos está propuesta

## Contexto

Un proyecto con DDD y arquitectura hexagonal se organiza en varios módulos Maven: un `pom.xml` general y uno por parte. Dejarlos fuera de la v1.0 dejaba afuera el caso principal del kit.

## Decisión

- La v1.0 trabaja con proyectos de uno o de varios módulos. Los comandos de `kit.jar` lo contemplan desde el primero que se escribe.
- El módulo de un archivo es el de la carpeta con `pom.xml` más cercana hacia arriba. El plan de la historia usa rutas desde la raíz del proyecto.
- `generic-java` funciona con uno o varios módulos. `hexagonal-ddd-bc` genera un proyecto de varios.
- **Propuesta:** en `hexagonal-ddd-bc` hay un módulo por *bounded context*, uno `shared` para lo compartido y uno `bootstrap` que arranca la aplicación. Las capas son paquetes dentro de cada módulo y ArchUnit controla sus dependencias.

## Consecuencias

Una prueba con tres módulos mostró qué tiene que resolver el kit:

- Correr un test de un módulo exige compilar antes los módulos de los que depende (`-pl <módulo> -am`) y agregar `-Dsurefire.failIfNoSpecifiedTests=false`. Sin esa opción, Maven falla en el primer módulo que no contiene el test.
- El reporte de JaCoCo de un módulo no cuenta lo que cubren los tests de otro. La cobertura se lee del reporte agregado.
- `jdeps` necesita las clases compiladas de todos los módulos para ubicar las dependencias entre ellos.
- Usar una clase de un módulo que no se declaró como dependencia no compila.
