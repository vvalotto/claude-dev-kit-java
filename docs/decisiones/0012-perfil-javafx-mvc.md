# 0012. En una aplicación de escritorio, solo la vista conoce JavaFX

- **Fecha:** 2026-12-31
- **Estado:** Propuesta

## Contexto

El kit base tiene `pyqt-mvc`, un perfil para aplicaciones de escritorio con PyQt6. En Java hay dos opciones vigentes para hacer ventanas: Swing, que viene con Java y casi no cambia, y JavaFX, que se agrega con Maven y es más parecida a PyQt.

## Decisión

- **JavaFX 21.** Es la serie con mantenimiento prolongado que corresponde a Java 21. Maven baja la versión para el sistema operativo donde se compila.
- **Un modelo, una vista y un controlador por panel, como en el kit base, con una diferencia:** el modelo es un `record` que no cambia y el controlador no usa JavaFX. En PyQt el controlador hereda de una clase de la biblioteca. Acá las decisiones se prueban como cualquier clase, en milisegundos.
- **Los paneles se comunican por avisos,** no entre sí. `app` crea y conecta todo.
- **Lo que puede tardar corre en segundo plano,** con una sola clase, `Tasks`, que los tests reemplazan por una cola.
- **Las vistas se escriben en Java y no en FXML.** Hay un solo lenguaje y el compilador revisa los nombres.
- **Los tests usan la ventana real con una pantalla en memoria** (TestFX y Monocle). Corren igual en GitHub y no ocupan el mouse.
- **El ejemplo son las reservas y no una calculadora,** la del kit base. Una calculadora no guarda datos ni espera a nadie, que es donde fallan las aplicaciones de escritorio. Además muestra las mismas reglas en una tercera interfaz, después de la terminal y el navegador.

## Consecuencias

- Las dependencias entre las piezas las controla `ArquitecturaTest`.
- Quien prefiera dibujar pantallas con Scene Builder necesita FXML. La guía dice cómo combinarlo.
- TestFX no tiene versiones frecuentes, y Monocle tiene que coincidir con la serie de JavaFX. Pasar a una serie nueva de JavaFX obliga a revisar las dos.
- La pantalla en memoria no muestra cómo se ve la ventana en cada sistema. El aspecto se verifica a mano.
- El perfil no arma instaladores.
