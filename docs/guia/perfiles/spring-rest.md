# Tutorial: `spring-rest`

Para una API web con base de datos, hecha con Spring Boot. El código se organiza por funcionalidad y separa tres capas: `web` recibe los pedidos, `domain` tiene las reglas y `data` guarda. Un test, `ArquitecturaTest`, falla si una capa usa otra que no debe.

Si es la primera vez que usás el kit, hacé antes la [primera historia](../primera-historia.md): explica las preguntas iniciales y las aprobaciones, que acá no se repiten.

Vamos a hacer una agenda de contactos, la del ejemplo [contactos-spring](../../../examples/contactos-spring/README.md).

## Preparar

```bash
mkdir contactos
cd contactos
git init
java -jar ruta/a/kit.jar install --profile spring-rest
mkdir -p docs/user-stories
curl -fL -o docs/user-stories/US-001.md https://raw.githubusercontent.com/vvalotto/claude-dev-kit-java/main/examples/contactos-spring/docs/user-stories/US-001.md
```

No hace falta instalar una base de datos: usa H2, que viaja dentro del programa y guarda en la carpeta `datos/`.

## Implementar

En Claude Code, dentro de esa carpeta: `/implement-us US-001`.

En los escenarios, fijate en los códigos de respuesta: 201 al crear, 400 si un dato es inválido, 404 si no existe, 409 si se repite. En el plan, que las reglas estén en `domain` y no en el controlador.

## Probar

```bash
./mvnw spring-boot:run
```

Cuando la terminal muestre `Started`, abrí <http://localhost:8080/swagger-ui.html>. Es una página para usar la API sin escribir código: elegí una operación, **Try it out**, completá los datos y **Execute**. Se termina con Ctrl+C.

Si el puerto está ocupado: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

## Comparar

El [plan](../../../examples/contactos-spring/docs/plans/US-001-plan.md) y el [reporte](../../../examples/contactos-spring/docs/reports/US-001-report.md) del ejemplo muestran una solución posible.

## Antes de publicarla en internet

El perfil no agrega usuarios ni contraseñas. Por eso la API solo responde a tu computadora. Abrirla a otras necesita, como mínimo, una historia para identificar a quien la usa.
