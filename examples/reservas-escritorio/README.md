# Mostrador del club

Una aplicación de escritorio para ver los horarios de las canchas y reservar desde una ventana, hecha con JavaFX. Las reglas no están acá: usa el módulo de reservas del ejemplo [reservas-hexagonal](../reservas-hexagonal/README.md), el mismo que usa el sitio [reservas-web](../reservas-web/README.md).

## Uso

Hace falta Java 21 o posterior. Maven se descarga solo, y también JavaFX. La primera vez, y cada vez que cambie el módulo de reservas, hay que instalarlo: Maven lo copia a una carpeta de esta computadora, de donde lo toma la aplicación.

```bash
(cd ../reservas-hexagonal && ./mvnw install -pl reservas -am -DskipTests)
./mvnw javafx:run
```

1. Elegí la cancha y el día. El día se escribe como 15/03/2027 o se elige en el calendario.
2. Tocá una hora libre, escribí el nombre y tocá **Reservar**.
3. La lista muestra el código y el nombre de cada reserva.

También se usa sin mouse: Tab para avanzar, espacio para elegir la hora y Enter para reservar. La terminal queda ocupada mientras la ventana está abierta; se termina al cerrar la ventana.

Las reservas quedan en `reservas.txt`. Para usar las mismas que la terminal, agregá al comando `-Djavafx.args=../reservas-hexagonal/reservas.txt`. También puede usar PostgreSQL, con la variable `CLUB_DB` que explica aquel ejemplo.

## Configuración

En `src/main/resources/mostrador/app/club.properties`:

| Clave | Qué define |
| --- | --- |
| `canchas` | Las canchas, separadas por comas |
| `abre`, `cierra` | A qué hora abre y cierra el club, de 0 a 23 |

## Tests

`./mvnw verify` corre todos. No abren ventanas en la pantalla ni usan el mouse: trabajan con una pantalla en memoria. No tocan `reservas.txt`. El aviso «Unsupported JavaFX configuration» no es un error.

## Estructura

| Carpeta | Qué contiene |
| --- | --- |
| `mostrador/app` | El arranque: crea los paneles y los conecta con el módulo de reservas |
| `mostrador/ui/agenda` | El panel con los horarios |
| `mostrador/ui/alta` | El panel para reservar |
| `mostrador/ui/events` | Los avisos entre los dos paneles |
| `mostrador/ui/tasks` | El trabajo en segundo plano, para que la ventana siempre responda |

Cada panel tiene tres partes: el modelo dice qué se ve, la vista lo dibuja y el controlador decide. Solo la vista y `app` usan JavaFX; lo controla `ArquitecturaTest`.

## Cómo se hizo

Es el ejemplo del perfil `javafx-mvc` de [claude-dev-kit-java](../../README.md). La historia [US-001](docs/user-stories/US-001.md) dejó los artefactos de las diez fases de `/implement-us`:

| Fase | Artefacto |
| --- | --- |
| 0 y 2 | [Contexto](docs/plans/US-001-context.md) y [plan](docs/plans/US-001-plan.md) |
| 1 y 6 | [Escenarios](src/test/resources/features/US-001-reservar-desde-el-mostrador.feature) |
| 3 a 5 | [Diseño de los tests](docs/plans/US-001-test-design.md) |
| 7 | [Informe de calidad](quality/reports/US-001-quality.json) |
| 9 | [Reporte final](docs/reports/US-001-report.md) |

La hizo Claude, sin una persona que aprobara. Para probar el kit, escribí una historia nueva en `docs/user-stories/`. Compilá el kit, instalalo en esta carpeta y abrí Claude Code acá:

```bash
java -jar ../../target/kit.jar install --profile javafx-mvc
claude
```

Después, en Claude Code: `/implement-us US-002`.
