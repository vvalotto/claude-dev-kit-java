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
