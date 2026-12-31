# Tutorial: `javafx-mvc`

Para una aplicación de escritorio, hecha con JavaFX. Cada parte de la ventana tiene tres piezas: el modelo dice qué se ve, la vista lo dibuja y el controlador decide. Solo la vista conoce JavaFX, y por eso lo demás se prueba sin abrir una ventana.

Si es la primera vez que usás el kit, hacé antes la [primera historia](../primera-historia.md): explica las preguntas iniciales y las aprobaciones, que acá no se repiten.

Vamos a hacer la ventana del mostrador de un club, con reglas que ya existen. Es la historia del ejemplo [reservas-escritorio](../../../examples/reservas-escritorio/README.md).

## Preparar

Las reglas están en otro ejemplo del repositorio, así que se practica en una copia. Si ya la tenés por el tutorial de `spring-webapp`, empezá en `mkdir`:

```bash
git clone https://github.com/vvalotto/claude-dev-kit-java
cd claude-dev-kit-java/examples
(cd reservas-hexagonal && ./mvnw install -pl reservas -am -DskipTests)
mkdir mi-mostrador
cd mi-mostrador
java -jar ruta/a/kit.jar install --profile javafx-mvc
mkdir -p docs/user-stories
cp ../reservas-escritorio/docs/user-stories/US-001.md docs/user-stories/
```

JavaFX no se instala: lo descarga Maven.

## Implementar

En Claude Code, dentro de `mi-mostrador`: `/implement-us US-001`.

Si pregunta dónde están las reglas, son las del módulo `ar.edu.ejemplo:reservas`, versión `0.1.0-SNAPSHOT`, y su paquete es `club.reservas`. En el plan, buscá dos paneles, la lista de horarios y el formulario, cada uno con su modelo, su vista y su controlador.

Los tests usan la ventana de verdad, con una pantalla en memoria: no vas a ver ventanas que se abren ni se mueve el mouse.

## Probar

```bash
./mvnw javafx:run
```

Elegí una hora libre, escribí un nombre y reservá. Después repetilo sin tocar el mouse, con Tab, espacio y Enter: es el último criterio.

## Comparar

El [plan](../../../examples/reservas-escritorio/docs/plans/US-001-plan.md) y el [reporte](../../../examples/reservas-escritorio/docs/reports/US-001-report.md) del ejemplo muestran una solución posible.

## Qué no incluye

El perfil no arma un instalador: la aplicación se abre con Maven.
