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

Pendiente. Se hace en una sesión nueva de Claude Code, con una persona que aprueba cada paso. El hito 3 se cierra cuando esta corrida termina sin tocar los archivos del kit.
