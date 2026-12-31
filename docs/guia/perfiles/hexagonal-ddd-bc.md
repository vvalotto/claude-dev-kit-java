# Tutorial: `hexagonal-ddd-bc`

Para sistemas donde lo difícil son las reglas del negocio. Sigue Domain-Driven Design: el sistema se divide en contextos, y en cada uno el dominio no conoce archivos, bases de datos ni pantallas. Lo que necesita de afuera lo pide con una interfaz, que se llama puerto.

Si es la primera vez que usás el kit, hacé antes la [primera historia](../primera-historia.md): explica las preguntas iniciales y las aprobaciones, que acá no se repiten.

Vamos a hacer reservas de canchas de un club, la historia del ejemplo [reservas-hexagonal](../../../examples/reservas-hexagonal/README.md).

## Preparar

```bash
mkdir club
cd club
git init
java -jar ruta/a/kit.jar install --profile hexagonal-ddd-bc --modules por-bc
mkdir -p docs/user-stories
curl -fL -o docs/user-stories/US-001.md https://raw.githubusercontent.com/vvalotto/claude-dev-kit-java/main/examples/reservas-hexagonal/docs/user-stories/US-001.md
```

`--modules` dice cómo se divide el proyecto. Un módulo es una parte con su propia carpeta y su propio `pom.xml`:

| División | Qué hace | Cuándo conviene |
| --- | --- | --- |
| `por-bc`, la sugerida | un módulo por contexto; las capas son carpetas que controla un test | casi siempre |
| `por-bc-y-capa` | cuatro módulos por contexto; el compilador impide que el dominio use lo de afuera | equipos grandes, o si querés la garantía más fuerte |

## Implementar

En Claude Code, dentro de esa carpeta: `/implement-us US-001`. Si pregunta el contexto, es `reservas`.

En el plan, mirá dónde queda cada regla. «Dos reservas no se superponen» tiene que estar en el dominio, en la pieza que conoce todas las reservas de un día (el agregado), y no en el comando que las guarda.

## Probar

El `README.md` que deja la historia trae el comando. En el ejemplo es así:

```bash
./mvnw package -DskipTests dependency:copy-dependencies -DincludeScope=runtime
java -cp "bootstrap/target/*:bootstrap/target/dependency/*" club.bootstrap.Club reservar cancha-1 2027-03-15 10:00 11:00 Ana
```

Repetí el segundo comando: tiene que rechazarla y decir qué horario está ocupado. `club.bootstrap.Club` es la clase del ejemplo; en tu proyecto puede llamarse distinto.

## Comparar

El [plan](../../../examples/reservas-hexagonal/docs/plans/US-001-plan.md) y el [reporte](../../../examples/reservas-hexagonal/docs/reports/US-001-report.md) del ejemplo muestran una solución posible.

## Cómo seguir

La [US-002](../../../examples/reservas-hexagonal/docs/user-stories/US-002.md) del ejemplo guarda las reservas en una base de datos PostgreSQL. Es donde se ve la ventaja: cambia un adaptador, y las reglas quedan igual. Las pantallas de [reservas-web](spring-webapp.md) y [reservas-escritorio](javafx-mvc.md) se agregaron de la misma forma.
