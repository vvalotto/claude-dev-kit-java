# Tutorial: `clean-architecture-bc`

Para sistemas con muchos canales y servicios externos que cambian. Las capas van de adentro hacia afuera, `entities`, `usecases`, `adapters` y `frameworks`, y el código solo puede apuntar hacia adentro.

Si es la primera vez que usás el kit, hacé antes la [primera historia](../primera-historia.md): explica las preguntas iniciales y las aprobaciones, que acá no se repiten.

## ¿Esta o la hexagonal?

Las dos protegen las reglas de la tecnología. Elegí esta si lo que más va a cambiar es lo de afuera: quién llama y a qué servicios. Elegí [`hexagonal-ddd-bc`](hexagonal-ddd-bc.md) si lo difícil son las reglas. La guía del perfil trae una [comparación más detallada](../../../skills/implement-us/guides/clean-architecture-bc.md#diferencias-con-hexagonal-ddd-bc).

Vamos a hacer altas y bajas de suscripciones, la historia del ejemplo [suscripciones-clean](../../../examples/suscripciones-clean/README.md).

## Preparar

```bash
mkdir suscripciones
cd suscripciones
git init
java -jar ruta/a/kit.jar install --profile clean-architecture-bc --modules por-bc-y-capa
mkdir -p docs/user-stories
curl -fL -o docs/user-stories/US-001.md https://raw.githubusercontent.com/vvalotto/claude-dev-kit-java/main/examples/suscripciones-clean/docs/user-stories/US-001.md
```

`por-bc-y-capa`, la división sugerida, hace un módulo por capa: si una de adentro usa otra de afuera, no compila. La otra opción es `por-bc`, con las capas como carpetas y un test que las controla.

## Implementar

En Claude Code, dentro de esa carpeta: `/implement-us US-001`. El perfil no exige un framework: cuando la Fase 2 arme el plan, pedí Spring Boot, que es lo que usa el ejemplo.

Es la historia más larga de los tutoriales, con siete criterios y unas doce tareas. En el plan, comprobá que haya un caso de uso por operación (dar de alta, cancelar, ver) y que ninguno nombre a Spring.

## Probar

```bash
./mvnw package -DskipTests
java -jar bootstrap/target/bootstrap-0.1.0-SNAPSHOT.jar
```

Cuando la terminal muestre `Started`, abrí <http://localhost:8080/swagger-ui.html>. Da de alta un email y repetilo: la segunda vez tiene que responder 409. Se termina con Ctrl+C. Si el puerto está ocupado, agregá `--server.port=8081` al segundo comando.

## Comparar

El [plan](../../../examples/suscripciones-clean/docs/plans/US-001-plan.md) y el [reporte](../../../examples/suscripciones-clean/docs/reports/US-001-report.md) del ejemplo muestran una solución posible.
