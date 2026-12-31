# Guía de diseño: javafx-mvc

**Perfil:** `customizations/javafx-mvc.json` · **Patrón:** un modelo, una vista y un controlador por panel; solo la vista conoce JavaFX

> El perfil dice **qué piezas** se crean; esta guía, **cómo se relacionan**. Si el `architecture_doc` del proyecto contradice una regla, manda ese documento.

## Las tres partes de un panel

Un panel es una parte de la ventana con una función propia: la lista de horarios, el formulario.

| Parte | Qué hace | Ejemplo |
|---|---|---|
| **Modelo** (`{Nombre}Model`) | `record` con todo lo que se ve en un momento dado. No cambia: cada acción crea otro | `AltaModel(turno, nombre, estado, mensaje)` |
| **Vista** (`{Nombre}View`) | dibuja el modelo con `mostrar(modelo)` y avisa qué hizo la persona, con métodos como `alConfirmar(Runnable)` | botones y campos |
| **Controlador** (`{Nombre}Controller`) | recibe lo que hizo la persona, le pide al negocio y entrega el modelo nuevo a un `Consumer<Modelo>` | `confirmar()` |

El recorrido va siempre en el mismo sentido:

```
persona → vista → controlador → negocio
            ↑          │
            └─ modelo ─┘
```

El controlador no conoce la vista: `Ventana` los conecta. Por eso lo que decide se prueba sin abrir una ventana.

## Dónde están las reglas del negocio

La ventana no las tiene. La Fase 2 anota en el plan cuál es el caso:

| Caso | Qué usa el controlador | Qué se crea acá |
|---|---|---|
| En un módulo aparte, por ejemplo uno hecho con `hexagonal-ddd-bc` | la `api` de ese módulo | solo `ui` y `app`; `app` conecta las piezas del módulo |
| En este proyecto | el servicio de `domain` | también `domain` y `data`, sin JavaFX en ninguno de los dos |

## Estructura

```
{paquete}/
├── app/                 arranque: Main, {Nombre}App, Ventana y Ajustes
├── ui/
│   ├── {panel}/         modelo, vista y controlador de un panel
│   ├── events/          avisos entre paneles
│   └── tasks/           trabajo en segundo plano
├── domain/              solo si las reglas están en este proyecto
└── data/                ídem
src/main/resources/{paquete}/app/
└── {nombre}.css         colores y tamaños
```

## Preparar un proyecto nuevo

1. `pom.xml`, a partir de `.claude/templates/maven/javafx-pom.xml`, y no de `pom.xml`. Borrá el bloque del módulo de negocio si no aplica.
2. `ArquitecturaTest.java`, en el paquete base dentro de `src/test/java`, a partir de `.claude/templates/architecture/JavafxMvcTest.java.tpl`.
3. `ui/tasks/Tasks.java`. JavaFX dibuja en un solo hilo, así que mientras ese hilo espera un archivo o una base, la ventana no responde. `Tasks` hace la espera en otro y vuelve con el resultado:

```java
public <T> void run(Supplier<T> trabajo, Consumer<T> listo, Consumer<String> fallo) {
    fondo.execute(() -> pantalla.execute(resultado(trabajo, listo, fallo)));
}
```

   En la aplicación, `fondo` es un `Executors.newSingleThreadExecutor()` y `pantalla`, `Platform::runLater`. En los tests, el test decide cuándo se hace cada cosa.
4. `app/Main.java`, que solo llama a `Application.launch({Nombre}App.class, args)`. Está aparte porque Java no puede abrir directamente una clase que extiende `Application` si JavaFX no está instalado con Java.
5. `app/Ventana.java`, que recibe el negocio, el reloj y `Tasks`, y devuelve la `Scene`. Así los tests abren la ventana real con otros datos.

Se abre con `./mvnw javafx:run`. Si las reglas están en otro proyecto Maven, hay que instalarlo antes con `./mvnw install` en su carpeta. Anotalo en el `README.md`.

## Dependencias permitidas

| Pieza | Puede usar | No puede usar |
|---|---|---|
| Modelo | el JDK, `ui.events` | JavaFX, el controlador, la vista |
| Controlador | su modelo, `ui.tasks`, `ui.events`, la `api` del negocio o `domain` | JavaFX, la vista, `data`, otro panel |
| Vista | JavaFX, su modelo | el controlador, el negocio, `ui.tasks`, otro panel |
| `app` | todo | — |
| `domain` y `data` | lo mismo que en `spring-rest`, sin Spring | JavaFX, `ui`, `app` |

## Reglas

1. **La vista no decide.** Pregunta al modelo: `confirmar.setDisable(!modelo.puedeConfirmar())`, y no `nombre.isBlank() || ...`.
2. **`mostrar(modelo)` dibuja todo,** no solo lo que cambió. Así la pantalla nunca queda a medias.
3. **Dibujar no cuenta como una acción.** Cambiar un campo por programa también avisa que cambió. La vista lo ignora mientras dibuja, con un `boolean dibujando`; si no, cada dibujo pide otro.
4. **Los botones y campos se reutilizan.** Si `mostrar` los cambia por otros iguales, se pierde el foco y quien usa el teclado vuelve al principio.
5. **Nada que pueda tardar corre en el hilo de la ventana:** archivos, base de datos y red pasan por `Tasks`.
6. **Mientras se guarda no se puede confirmar otra vez.** Lo dice el modelo, y el controlador también lo controla.
7. **Una respuesta que llega tarde no se muestra.** Si la persona ya pidió otra cosa, se descarta: el controlador numera los pedidos.
8. **Todo error se muestra en la ventana,** con una forma de reintentar y sin borrar lo que la persona escribió. Un error en segundo plano que nadie recibe no se ve en ningún lado.
9. **Los paneles no se conocen.** Uno avisa por `ui.events` y los demás escuchan. Después de guardar, también si salió mal, se avisa que hubo un cambio.
10. **Las reglas no se copian en la ventana.** Puede no dejar elegir un horario ocupado, pero quien lo rechaza es el negocio: otra persona pudo reservarlo recién.
11. **La vista se escribe en Java.** FXML, el formato de JavaFX para describir pantallas, se admite si el proyecto ya lo usa. La clase `Controller` que pide FXML es parte de la vista y se llama `{Nombre}View`.
12. **Se puede usar con teclado y con lector de pantalla:** cada campo tiene un `Label` con `setLabelFor`, Enter confirma con `setDefaultButton(true)`, y el color no es la única señal.
13. **Cada control que usa un test tiene un `id`.** El aspecto va en el `.css`, no en `setStyle`.
14. **Un texto que viene de los datos se muestra tal cual:** en un botón, `setMnemonicParsing(false)`; si no, un guion bajo desaparece.
15. **La hora entra como `Clock`,** desde `app`.
16. **`stop()` cierra lo que `start()` abrió.** Un hilo sin cerrar deja el programa abierto cuando ya no hay ventana.

## Tests

| Qué | Cómo | Nombre |
|---|---|---|
| Modelo, controlador, `events` y `tasks` | JUnit sin JavaFX, con el negocio real o en memoria | `*Test` |
| Ventana y aplicación | TestFX, con la pantalla en memoria | `*IT` |
| Escenarios | TestFX, con la ventana completa | `*BddTest` |

La plantilla del `pom.xml` configura TestFX con Monocle, una pantalla en memoria: los tests no abren ventanas ni necesitan un monitor.

```java
FxToolkit.registerPrimaryStage();
FxToolkit.setupScene(() -> new Ventana(negocio, reloj, tasks).escena());
FxToolkit.showStage();
new FxRobot().clickOn("#nombre").write("Ana");
WaitForAsyncUtils.waitForFxEvents();
```

- **El test decide cuándo termina lo que va en segundo plano:** guarda las tareas en una cola y las corre cuando quiere. Así se mira qué se ve mientras tanto, sin `Thread.sleep`.
- Después de cada acción, `WaitForAsyncUtils.waitForFxEvents()` espera a que la ventana termine de dibujar.
- Una clase de ayuda junta las acciones: `elegirHora("10:00")`. Los tests y los pasos hablan de la tarea, no de los controles.
- Hacé un caso completo solo con el teclado, sin `clickOn`, que mire dónde queda el foco.
- Para la aplicación entera, `FxToolkit.setupApplication` con su archivo en una carpeta temporal. Nunca los datos del programa.
- El aviso «Unsupported JavaFX configuration: classes were loaded from 'unnamed module'» no es un error.
- El aspecto no se prueba con estos tests: se mira en la ventana, también al achicarla.

## Anti-patrones

- Una vista que llama al negocio desde un `setOnAction`.
- Un controlador que recibe un `TextField` o devuelve un `Node`.
- `Platform.runLater` fuera de `app`.
- Propiedades de JavaFX (`StringProperty`) en el dominio.

## Cómo verificar

`ArquitecturaTest` comprueba la tabla de dependencias. Corre con `.claude/kit test unit`, sin abrir una ventana. Si falla, el código está mal ubicado: corregilo. No borres ni aflojes una regla.

El resto se revisa por lectura. Estos comandos deben dar vacío:

```bash
# Regla 5: esperas o hilos propios en la ventana
grep -rnE "Thread\.sleep|new Thread|runLater" src/main/java --include=*.java | grep -v "/app/"
# Regla 13: aspecto dentro del código
grep -rn "setStyle(" src/main/java
```

## Fuera de este perfil

Armar un instalador (`jpackage`) y traducir la aplicación a otros idiomas. Si una historia lo pide, tratalo como una decisión de arquitectura.
