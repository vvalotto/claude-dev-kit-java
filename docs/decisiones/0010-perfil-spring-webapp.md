# 0010. Las páginas las arma el servidor y las reglas quedan afuera

- **Fecha:** 2026-12-31
- **Estado:** Propuesta

## Contexto

El kit base tiene `flask-webapp`, un perfil para sitios que no tienen reglas ni base de datos: le piden todo a otro programa. En Java, las reglas pueden estar en un módulo aparte, sin necesidad de otro programa en marcha.

## Decisión

- **Las páginas las arma el servidor, con Thymeleaf.** Funcionan sin JavaScript, y hay un solo lenguaje para programar y probar.
- **Las reglas están en un módulo aparte o en el mismo proyecto.** Si están aparte, el sitio usa solo la `api` del módulo; `config` conecta el resto. Lo controla `ArquitecturaTest`.
- **Spring Security viene incluido, aunque el sitio no pida usuario.** Protege los formularios de los pedidos que manda otro sitio (CSRF) y limita lo que el navegador puede cargar.
- **Los escenarios usan HtmlUnit,** un navegador sin pantalla que descarga Maven. No hay que instalar un navegador.
- **El ejemplo son las reservas y no un blog,** el del kit base. Así se prueba que se pueden agregar pantallas sin tocar las reglas.

## Consecuencias

- El sitio y las reglas corren en el mismo programa. Si otro equipo necesita las reglas, hace falta una API.
- El módulo de reservas se instala antes de compilar el sitio, porque son proyectos distintos. En un proyecto real conviene que sean módulos del mismo.
- HtmlUnit no muestra cómo se ve una página. El aspecto y el uso con teclado se verifican a mano.
