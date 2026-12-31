# Tutorial: `spring-webapp`

Para un sitio con páginas, hecho con Spring Boot y Thymeleaf. El servidor arma cada página y no hace falta JavaScript. Las reglas del negocio pueden estar en el mismo proyecto o en un módulo aparte.

Si es la primera vez que usás el kit, hacé antes la [primera historia](../primera-historia.md): explica las preguntas iniciales y las aprobaciones, que acá no se repiten.

Vamos a ponerle páginas a un sistema de reservas que ya existe. Es la historia del ejemplo [reservas-web](../../../examples/reservas-web/README.md), y muestra el caso más interesante: agregar una pantalla sin tocar las reglas.

## Preparar

Las reglas están en otro ejemplo del repositorio, así que se practica en una copia:

```bash
git clone https://github.com/vvalotto/claude-dev-kit-java
cd claude-dev-kit-java/examples
(cd reservas-hexagonal && ./mvnw install -pl reservas -am -DskipTests)
mkdir mi-sitio
cd mi-sitio
java -jar ruta/a/kit.jar install --profile spring-webapp
mkdir -p docs/user-stories
cp ../reservas-web/docs/user-stories/US-001.md docs/user-stories/
```

El tercer comando compila el módulo de reservas y lo deja en una carpeta de tu computadora, de donde lo toman otros proyectos.

## Implementar

En Claude Code, dentro de `mi-sitio`: `/implement-us US-001`.

Si pregunta dónde están las reglas, son las del módulo `ar.edu.ejemplo:reservas`, versión `0.1.0-SNAPSHOT`, y su paquete es `club.reservas`. En el plan, comprobá que el sitio use la `api` de ese módulo y que no repita ninguna regla.

El último criterio, usarlo con el teclado y en un teléfono, se comprueba a mano: la Fase 6 te explica cómo y espera tu respuesta.

## Probar

```bash
./mvnw spring-boot:run
```

Cuando la terminal muestre `Started`, abrí <http://localhost:8080>. Elegí una hora libre, reservá y volvé a la lista: tiene que aparecer ocupada. Se termina con Ctrl+C.

## Comparar

El [plan](../../../examples/reservas-web/docs/plans/US-001-plan.md) y el [reporte](../../../examples/reservas-web/docs/reports/US-001-report.md) del ejemplo muestran una solución posible.

## En tu proyecto

Si las reglas todavía no existen, van en el mismo proyecto: el perfil también contempla las capas `domain` y `data`, iguales a las de [spring-rest](spring-rest.md). Decilo cuando la Fase 2 lo pregunte.
