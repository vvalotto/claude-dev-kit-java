# Agenda de contactos

Una API web para guardar contactos, hecha con Spring Boot. Trae Swagger UI, una página que muestra las operaciones y permite probarlas desde el navegador.

## Uso

Hace falta Java 21 o posterior. Maven se descarga solo. No hay que instalar una base de datos.

```bash
./mvnw spring-boot:run
```

Cuando la terminal muestre `Started AgendaApplication`, abrí <http://localhost:8080/swagger-ui.html>. Para crear un contacto: `POST /api/contactos`, **Try it out**, cambiá los datos y **Execute**. La terminal queda ocupada mientras funciona; se termina con Ctrl+C.

| Operación | Qué hace | Si sale bien |
| --- | --- | --- |
| `GET /api/contactos` | Muestra todos, ordenados por nombre | 200 |
| `GET /api/contactos/{id}` | Muestra uno | 200 |
| `POST /api/contactos` | Crea uno | 201 |
| `PUT /api/contactos/{id}` | Reemplaza sus datos | 200 |
| `DELETE /api/contactos/{id}` | Lo borra | 204 |

Los errores son 400 (dato inválido), 404 (no existe) y 409 (email repetido), con la explicación en `detail`.

Los contactos quedan en la carpeta `datos/`. Para empezar de cero, cerrá la aplicación y borrá esa carpeta. La API no pide contraseña: por eso solo responde a esta computadora.

Si el puerto 8080 está ocupado: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

## Tests

`./mvnw verify` corre todos. Usan una base en memoria y no tocan `datos/`.

## Estructura

| Carpeta | Qué contiene |
| --- | --- |
| `agenda/contactos/domain` | Las reglas: qué es un contacto válido y qué se puede hacer con él |
| `agenda/contactos/data` | Cómo se guardan los contactos en la base |
| `agenda/contactos/web` | Las rutas, los cuerpos de los pedidos y los códigos de error |
| `src/main/resources/db/migration` | La definición de las tablas |

`ArquitecturaTest` controla que el dominio no use Spring ni la base, y que la web no llegue a los datos sin pasar por él.

## Cómo se hizo

Es el ejemplo del perfil `spring-rest` de [claude-dev-kit-java](../../README.md). La historia [US-001](docs/user-stories/US-001.md) pasó por las diez fases de `/implement-us`:

| Fase | Artefacto |
| --- | --- |
| 0 y 2 | [Contexto](docs/plans/US-001-context.md) y [plan](docs/plans/US-001-plan.md) |
| 1 y 6 | [Escenarios](src/test/resources/features/US-001-administrar-contactos.feature) |
| 3 a 5 | [Diseño de los tests](docs/plans/US-001-test-design.md) |
| 7 | [Informe de calidad](quality/reports/US-001-quality.json) |
| 9 | [Reporte final](docs/reports/US-001-report.md) |

Las fases las siguió Claude, sin una persona que aprobara. Para probar el kit, escribí una historia nueva en `docs/user-stories/`. Compilá el kit, instalalo en esta carpeta y abrí Claude Code acá:

```bash
java -jar ../../target/kit.jar install --profile spring-rest
claude
```

Después, en Claude Code: `/implement-us US-002`.
