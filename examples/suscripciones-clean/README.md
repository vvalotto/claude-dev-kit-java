# Suscripciones

Un servicio para dar de alta y cancelar suscripciones, hecho con Clean Architecture. Trae Swagger UI, una página para probarlo desde el navegador.

## Uso

Hace falta Java 21 o posterior. Maven se descarga solo. No hay que instalar una base de datos.

```bash
./mvnw package -DskipTests
java -jar bootstrap/target/bootstrap-0.1.0-SNAPSHOT.jar
```

Cuando la terminal muestre `Started ServicioApplication`, abrí <http://localhost:8080/swagger-ui.html>. Para dar de alta: `POST /api/suscripciones`, **Try it out**, cambiá los datos y **Execute**. La terminal queda ocupada mientras funciona; se termina con Ctrl+C.

| Operación | Qué hace | Si sale bien |
| --- | --- | --- |
| `POST /api/suscripciones` | Da de alta un email con el plan `basico` o `premium` | 201 |
| `POST /api/suscripciones/{id}/cancelacion` | La cancela | 200 |
| `GET /api/suscripciones/{id}` | La muestra | 200 |

Los errores son 400 (dato inválido), 404 (no existe) y 409 (el email ya tiene una activa, o ya estaba cancelada), con la explicación en `detail`.

Cada alta y cada baja se avisan en `datos/avisos.txt`, en lugar de mandar un correo. Si el aviso falla, la operación queda hecha y la respuesta dice `"avisado": false`.

Las suscripciones también quedan en `datos/`. Para empezar de cero, cerrá el servicio y borrá esa carpeta. No pide contraseña: por eso solo responde a esta computadora. Si el puerto 8080 está ocupado, agregá `--server.port=8081` al final del segundo comando.

## Tests

`./mvnw verify` corre todos. No tocan `datos/`.

## Estructura

Cada carpeta es un módulo de Maven, y el código apunta siempre hacia las de arriba:

| Módulo | Qué contiene | Usa Spring |
| --- | --- | --- |
| `suscripciones/entities` | Las reglas: qué email y qué plan valen, y que no se cancela dos veces | no |
| `suscripciones/usecases` | Las operaciones y lo que necesitan de afuera (`ports`) | no |
| `suscripciones/adapters` | El controller, que arma pedidos y respuestas, y el archivo de avisos | no |
| `suscripciones/frameworks` | Las rutas HTTP y la base de datos | sí |
| `bootstrap` | El arranque: elige qué base y qué avisos se usan | sí |

El compilador impide que un módulo use a los de abajo. `ArquitecturaTest` controla el resto; por ejemplo, que `adapters` no use las `entities`.

**Para comparar:** [`reservas-hexagonal`](../reservas-hexagonal/README.md) resuelve lo mismo con arquitectura hexagonal. La [guía del perfil](../../skills/implement-us/guides/clean-architecture-bc.md) explica las diferencias y cuándo conviene cada una.

## Cómo se hizo

Es el ejemplo del perfil `clean-architecture-bc` de [claude-dev-kit-java](../../README.md). La historia [US-001](docs/user-stories/US-001.md) pasó por las diez fases de `/implement-us`:

| Fase | Artefacto |
| --- | --- |
| 0 y 2 | [Contexto](docs/plans/US-001-context.md) y [plan](docs/plans/US-001-plan.md) |
| 1 y 6 | [Escenarios](bootstrap/src/test/resources/features/US-001-alta-y-baja-de-suscripciones.feature) |
| 3 a 5 | [Diseño de los tests](docs/plans/US-001-test-design.md) |
| 7 | [Informe de calidad](quality/reports/US-001-quality.json) |
| 9 | [Reporte final](docs/reports/US-001-report.md) |

Las fases las siguió Claude, sin una persona que aprobara. Para probar el kit, escribí una historia nueva en `docs/user-stories/`. Compilá el kit, instalalo en esta carpeta y abrí Claude Code acá:

```bash
java -jar ../../target/kit.jar install --profile clean-architecture-bc --modules por-bc-y-capa
claude
```

Después, en Claude Code: `/implement-us US-002`.
