# Hallazgos de las corridas de prueba

Qué pasó al usar el kit con una historia real, y qué se cambió en el kit por eso.

## Corrida 1: `csv-tool`, US-001

Historia: [filtrar y convertir archivos CSV](../examples/csv-tool/docs/user-stories/US-001.md). Seis criterios, siete tareas, fases 0 a 9. Terminó aprobada, con 97,86 % de cobertura.

**Cómo se hizo.** Claude siguió los archivos de las fases paso a paso y ejecutó los comandos reales del kit instalado. Hay dos diferencias con el uso normal:

- No se escribió `/implement-us` en Claude Code. Falta comprobar que el comando aparece, que los permisos del encabezado alcanzan y que el agente sigue las fases sin ayuda.
- Las aprobaciones las simuló Claude. No hubo una persona que pidiera ajustes o rechazara, así que esos caminos no se probaron. Los tiempos del reporte tampoco sirven como referencia.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 1 | 3 | Al cerrar la primera tarea, que era trivial, `kit test unit` fallaba porque todavía no había ningún test | La fase acepta que el proyecto compile mientras no haya tests |
| 2 | 3 | La fase no decía qué hacer con las clases que el perfil prueba solo en integración, como la que lee archivos | Se implementan sin test unitario y `test-design.md` anota que se prueban en la Fase 5 |
| 3 | 3 y 5 | Si fallaba un caso de un test con varios valores, el resultado decía `[1]` y no qué caso era | La plantilla de `pom.xml` configura los resultados para que muestren los datos del caso |
| 4 | 5 | Pedía un test de integración para clases que el test unitario ya usaba juntas y reales | Se justifica con `n/a`, después de comprobar en el test que no hay un doble |

El tercero solo llega a los proyectos nuevos. En uno existente hay que copiar a mano el bloque `statelessTestsetReporter` de la plantilla.

### Lo que funcionó

- La Fase 4 encontró un error real cuando todos los tests pasaban: `csv-tool` perdía una fila si su único valor era un texto vacío entre comillas. Apareció al buscar una entrada para cada rama del código.
- Ver los tests en rojo antes de implementar funcionó en las tareas con lógica. `kit test` distinguió el rojo de un error de compilación.

## Corrida 2: `csv-tool`, US-002

Historia: [combinar y resumir archivos CSV](../examples/csv-tool/docs/user-stories/US-002.md). Cinco criterios, cuatro tareas, fases 0 a 9. La hizo una persona con `/implement-us US-002`, en una sesión nueva de Claude Code. Terminó aprobada, con 96,43 % de cobertura, **sin tocar los archivos del kit**.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 5 | Todas | Pedía aprobación en cada fase y en cada componente: doce veces en esta historia | Se aprueban los escenarios, el plan y la documentación. Las demás fases siguen solas si pasan sus verificaciones ([decisión 0007](decisiones/0007-tres-aprobaciones.md)) |
| 6 | Todas | El tracking guardaba todas las fases como aprobadas sin el usuario, aunque las había aprobado | `kit track end-phase` recibe `--approved` |
| 7 | 8 | El README quedó sin enlace al reporte, que recién se crea en la Fase 9 | La fase agrega el enlace, porque la ruta se conoce de antemano |
| 8 | 3 | Un número salía con coma decimal en una computadora y con punto en otra. Lo detectó un test unitario | La guía de `generic-java` pide fijar el formato con `Locale.ROOT` |
| 9 | 9 | El reporte mostraba menos tiempo que el tracking, porque se genera antes de cerrar la Fase 9 | El reporte lo aclara y dice dónde ver el tiempo final |

No quedó registrado si se pidió algún ajuste o rechazo.

## Corrida 3: `csv-tool`, US-003

Historia: [ordenar filas y elegir columnas](../examples/csv-tool/docs/user-stories/US-003.md). Cinco criterios, cuatro tareas, fases 0 a 9. La hizo una persona en una sesión real de Claude Code. Terminó aprobada, con 97,52 % de cobertura, sin tocar los archivos del kit.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 10 | 7 | Si una fase obligaba a repetir otras, ese tiempo se contaba dos veces en la tabla por fase | Los reportes muestran el tiempo propio de cada fase, sin el de las otras ni las pausas |
| 11 | 3 | `stats` y `sort` tomaban `NaN` y `10d` como números, porque Java los acepta. El error viene de la US-002 y pasó dos veces por las diez fases | La Fase 3 pide probar lo que la biblioteca acepta y el usuario no espera. El ejemplo quedó corregido |

### Lo que funcionó

- **Tres aprobaciones:** el tracking registra al usuario solo en los escenarios, el plan y la documentación.
- **El control de calidad sin supervisión:** la Fase 7 rechazó un método demasiado complejo. El agente lo dividió sin cambiar el umbral y repitió las fases 3 a 6 antes de seguir.

## Corrida 4: `reservas-hexagonal`, US-001

Historia: [reservar un recurso](../examples/reservas-hexagonal/docs/user-stories/US-001.md). Seis criterios, doce tareas, fases 0 a 9, en un proyecto nuevo de dos módulos con el perfil `hexagonal-ddd-bc`. Terminó aprobada, con 97,58 % de cobertura.

**Cómo se hizo.** Igual que la corrida 1: Claude siguió las fases con los comandos reales del kit, sin `/implement-us` y sin una persona. El tracking no registra ninguna aprobación del usuario. Los tiempos no sirven como referencia.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 12 | 0 | La guía pedía crear el módulo `shared` antes de la primera historia, y quedaba vacío | Se crea cuando dos contextos lo necesitan |
| 13 | 2 | La guía no decía qué agregado cuida una regla que compara varias reservas, ni en qué tarea van las excepciones | La guía responde las dos cosas |
| 14 | 2 | La guía pedía entidades hijas sin `public`, pero el repositorio, que está en otro paquete, tiene que crearlas | Si la pieza no cambia ni tiene comportamiento, es un `record` público. Falta probar el caso con comportamiento |
| 15 | 5 | La fase pedía nombres de test distintos de los del perfil | El nombre sale del perfil |
| 16 | 5 | La tabla pedía una fila por dependencia: 36, casi todas sin test propio | Una fila puede agrupar destinos. El comando ya lo aceptaba. Quedaron 15 |

### Lo que funcionó

- **Las capas:** se agregó a propósito una clase del dominio que lee la hora, y el build falló con el nombre de la regla.
- **Varios módulos:** la cobertura y las dependencias se midieron bien entre `reservas` y `bootstrap`.

## Corrida 5: `reservas-hexagonal`, US-002

Historia: [compartir las reservas en una base de datos](../examples/reservas-hexagonal/docs/user-stories/US-002.md). Tres criterios, tres tareas, fases 0 a 9. Terminó aprobada, con 95,37 % de cobertura. La hizo Claude, igual que la corrida 4.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 17 | 5 | La fase hablaba de «una base de prueba» sin decir cómo armarla | Hay una plantilla, con un PostgreSQL real que descarga Maven y no necesita Docker |
| 18 | 2 | La guía no decía qué pasa si dos programas cargan el mismo agregado a la vez | El contrato del puerto lo dice y la Fase 5 pide probarlo |

### Lo que funcionó

- **El dominio no cambió:** pasar del archivo a PostgreSQL fue otro repositorio y una línea en el arranque. En la API y los casos de uso no se tocó nada.
- **La base real:** el rechazo de dos reservas simultáneas depende de una restricción de PostgreSQL. Un doble en memoria no la puede probar.

## Corrida 6: `contactos-spring`, US-001

Historia: [administrar contactos](../examples/contactos-spring/docs/user-stories/US-001.md). Ocho criterios, nueve tareas, fases 0 a 9, en un proyecto nuevo con el perfil `spring-rest`. Terminó aprobada, con 100 % de cobertura. La hizo Claude, igual que la corrida 4.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 19 | 0 | `kit tools` no reconocía JUnit en un proyecto con Spring Boot 4, que lo trae dentro de otras dependencias | Las reconoce |
| 20 | 0 | La fase siempre proponía la plantilla general de `pom.xml`, que no tiene Spring | Usa la que indica la guía del perfil |
| 21 | 0 | Las reglas de capas fallaban en un proyecto nuevo, porque todavía no había clases que revisar | Una regla pasa mientras su capa está vacía |
| 22 | 2 | El orden por nombre estaba en la consulta a la base, que deja «Álvaro» después de «Zoe» | La guía pide resolverlo en el servicio |

### Lo que funcionó

- **Los pedidos simultáneos:** de seis altas con el mismo email a la vez, la restricción de la base dejó entrar una. Las demás recibieron 409.
- **Las capas:** se violaron a propósito las cinco reglas, y cada una falló con su nombre.

## Corrida 7: `reservas-web`, US-001

Historia: [reservar desde el navegador](../examples/reservas-web/docs/user-stories/US-001.md). Siete criterios, siete tareas, fases 0 a 9, en un proyecto nuevo con el perfil `spring-webapp`. Terminó aprobada, con 98,43 % de cobertura. La hizo Claude, igual que la corrida 4.

Antes, `reservas-hexagonal` sumó la [US-003](../examples/reservas-hexagonal/docs/user-stories/US-003.md): el sitio necesitaba los horarios ocupados.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 23 | 2 | El perfil no decía dónde va la configuración que usan las páginas, como las canchas | Hay una pieza `settings` |
| 24 | 5 | Buscar una reserva escribiendo «100%» daba un error sin explicación: Spring Security rechaza algunos caracteres en la dirección | La guía pide mandar como parámetro lo que se escribe, y probarlo |
| 25 | 6 | HtmlUnit lee «12:00» como «00:00» en un campo de hora. En un navegador real funciona | La guía lo advierte |
| 26 | 6 | Al arrancar, Spring mostraba una contraseña inventada, aunque el sitio no pide usuario | La guía incluye la línea que lo evita |
| 27 | 9 | Una fase quedó abierta y otra sin medir, por un error al dar los comandos. `kit track end` cerró la historia sin decir nada | Avisa qué fases quedaron abiertas |

### Lo que funcionó

- **Las reglas no cambiaron:** el sitio usa el módulo tal como está, con el mismo archivo de reservas que la terminal.
- **El error más grave apareció antes de hacer las pantallas:** con el archivo, dos reservas a la vez podían pisarse. En la terminal es raro; en un sitio, no.
- **Las capas y el HTML:** se usó a propósito una clase interna del módulo, y falló la regla. Se mostró un nombre sin protección, y falló el escenario del criterio 6.

## Corrida 8: `reservas-hexagonal`, US-004

Historia: [reconocer una reserva por un código fácil de recordar](../examples/reservas-hexagonal/docs/user-stories/US-004.md). La pidió Victor después de usar el sitio: el número largo era incómodo y, si se perdía, no había forma de encontrar la reserva. Cinco criterios, siete tareas, fases 0 a 9. Terminó aprobada, con 98,43 % de cobertura. La hizo Claude, igual que la corrida 4.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 28 | 5 | Los tests de la corrida 7 guardaban a la vez, pero no leían mientras otro guardaba. En ese instante el archivo no existía y la agenda parecía vacía. Falló una vez en la integración continua | El archivo se reemplaza de una sola vez, y hay un test que lee sin parar mientras otro guarda |
| 29 | 6 | Los repositorios reconocían una reserva guardada porque era igual a otra. Con códigos cortos, a dos personas con el mismo nombre se les confirmaba el mismo horario | La guía hexagonal pide que el agregado diga qué piezas son nuevas |
| 30 | 6 | Con PostgreSQL, varias personas que pedían el mismo horario a la vez podían quedar esperándose entre sí. La base cancelaba a las que sobraban y veían «No se pudo usar la base de datos» en lugar de «ya está reservado». Estaba desde la US-002 y falló una vez en la integración continua | Se guarda de a uno por vez, y hay un test que provoca la espera cruzada |

### Lo que funcionó

- **Los escenarios de una historia anterior protegieron a esta:** el problema 29 lo mostró el escenario de reservas simultáneas de la US-003, que nadie había tocado.

## Corrida 9: `reservas-web`, US-002

Historia: [ver en la lista quién reservó y con qué código](../examples/reservas-web/docs/user-stories/US-002.md). Cinco criterios, tres tareas, fases 0 a 9. La corrió Victor en su Mac, con sus aprobaciones. Terminó aprobada, con 100 % de cobertura y sin reabrir fases.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 31 | 5 | La fase pedía `kit test all`, que incluye los escenarios de la historia. Todavía no tenían pasos, así que fallaban, y hubo que escribirlos antes de la Fase 6 | La Fase 5 corre los tests de integración y los unitarios. Todo junto corre en la Fase 6 |

### Lo que funcionó

- **Las aprobaciones fueron las previstas:** escenarios, plan y documentación. La Fase 6 pidió una más porque un nombre largo en un teléfono se comprueba a mano.
- **Mirar la página encontró algo que los escenarios no decían:** un primer nombre muy largo da un código igual de largo. Quedó como deuda del módulo de reservas.

## Corrida 10: `suscripciones-clean`, US-001

Historia: [alta y baja de suscripciones](../examples/suscripciones-clean/docs/user-stories/US-001.md). Siete criterios, doce tareas, fases 0 a 9. Terminó aprobada, con 98,88 % de cobertura. La hizo Claude, igual que la corrida 4. Es la primera con un módulo por contexto y capa.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 32 | 5 | Con Spring Boot en un proyecto de varios módulos, los tests de integración de `bootstrap` no encontraban sus propias clases: el archivo ejecutable las guarda en otra carpeta | La guía del perfil indica la configuración que falta |

### Lo que funcionó

- **El compilador cuida las capas:** usar un puerto desde `entities` no compila. Lo que el compilador no ve, como un adaptador que usa una entity, lo rechaza `ArquitecturaTest`.
- **`kit edges`, `coverage` y `quality` funcionaron con módulos anidados,** como `suscripciones/usecases`, sin cambios.

## Corrida 11: `/adapt-project` en dos proyectos que ya existían

La hizo Claude en copias descartables, sin las respuestas de un usuario. En [software_limpio_java](https://github.com/vvalotto/software_limpio_java), de siete `pom.xml`, creó el perfil y la guía, y llevó una historia de prueba por las verificaciones de contexto, plan, tests, cobertura y dependencias. En [spring-petclinic](https://github.com/spring-projects/spring-petclinic), de un solo módulo y sin capas, creó y validó el perfil, sin escribir la guía.

### Problemas encontrados

| # | Paso | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 33 | 2 | `kit profile` daba por buenas las rutas que empiezan con una variable, como `{modulo}/`, porque solo miraba la parte fija | Compara la ruta completa con las carpetas del proyecto |
| 34 | 2 | Después de instalar el kit, spring-petclinic dejó de compilar: revisa todos los archivos en busca de direcciones `http://`, y las hay en `.claude/` | El paso explica qué hacer si el error nombra archivos de `.claude/` |
| 35 | 5 | `CLAUDE.md` seguía nombrando el perfil anterior | El paso pide actualizarlo |

### Lo que funcionó

- **`jdeps` mostró las dependencias reales en segundos.** En software_limpio_java confirmó lo que dicen sus decisiones: los agentes usan `core` y nunca se usan entre sí.
- **`kit edges`, `coverage`, `plan` y `context` funcionaron en un proyecto que no nació con el kit,** después de agregar JaCoCo y Failsafe al `pom.xml`.
- **Una ruta mal escrita a propósito** se detectó en el perfil nuevo.

### Lo que falta probar

- La conversación con una persona: las preguntas, las correcciones y la aprobación.
- `kit quality` en software_limpio_java. Al crear `softwarelimpio.toml` en la raíz fallan sus propios tests del plugin de Maven, porque los proyectos de ejemplo que usan toman esa configuración. Pasa también sin el kit.

## Corrida 12: `reservas-escritorio`, US-001

Historia: [reservar desde el mostrador](../examples/reservas-escritorio/docs/user-stories/US-001.md). Siete criterios, siete tareas. Terminó aprobada, con 98,35 % de cobertura. La hizo Claude junto con el perfil `javafx-mvc`: el código se escribió antes de recorrer las fases. Sirve para probar el perfil, la guía y las verificaciones, no el recorrido.

### Problemas encontrados

| # | Fase | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 36 | 5 | La lista volvía a crear sus botones en cada cambio, y quien usaba el teclado perdía el lugar | La guía pide reutilizar los controles y hacer un caso completo solo con el teclado |
| 37 | 3 | Al actualizar, la lista se vaciaba. Al dejar los horarios a la vista, lo que se elegía mientras tanto se perdía | La guía pide numerar los pedidos, y el ejemplo tiene un test para ese caso |

### Lo que funcionó

- **Las mismas reglas en una tercera interfaz:** el módulo de reservas no cambió.
- **La ventana real se prueba sin pantalla,** con clics y teclas, igual en GitHub y en una computadora.

### Lo que falta probar

- Una historia completa con `/implement-us` en este perfil.
- Cómo se ve la ventana en macOS y Windows.

## Revisión para la guía de usuario

Claude recorrió la instalación como alguien que no conoce el kit, para escribir la [guía](guia/README.md). Ejecutó los comandos de preparación de los seis tutoriales. No repitió las historias en Claude Code.

| # | Dónde | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 38 | `install` | Los perfiles aparecían por orden alfabético: quien tocaba Enter sin elegir recibía `clean-architecture-bc`, el más exigente | Primero aparece `generic-java` |
| 39 | Proyecto clonado | `.claude/lib/` no se sube a Git, y `.claude/kit` respondía «Unable to access jarfile» | El mensaje dice qué falta y cómo instalarlo |

## Uso en equipo

Victor va a usar el kit en un proyecto con varios desarrolladores. Claude lo revisó con dos copias del mismo repositorio.

| # | Dónde | Qué pasó | Qué se cambió |
| --- | --- | --- | --- |
| 40 | Proyecto clonado | `install` cambiaba la fecha en `config.json`: cada persona del equipo tenía una diferencia para subir | Si nada más cambió, conserva la fecha |
| 41 | Proyecto clonado | Con otra versión de `kit.jar`, el error decía que alguien había modificado los archivos | Nombra las dos versiones y cuál usar |
| 42 | Ajustes de una persona | La única forma era editar los archivos del kit, que se suben a Git | `.claude/kit-local.md`, que Git no sube |
