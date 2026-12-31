# Primera historia

Vamos a hacer un programa chico: dividir la cuenta de una comida. Alcanza para ver las diez fases. Hace falta tener [lo necesario instalado](instalacion.md#qué-hace-falta) y `kit.jar` descargado.

## 1. Crear el proyecto

```bash
mkdir dividir-cuenta
cd dividir-cuenta
git init
java -jar ruta/a/kit.jar install --profile generic-java
```

## 2. Escribir la historia

Creá el archivo `docs/user-stories/US-001.md` con este contenido:

```markdown
# US-001 — Dividir la cuenta

**Puntos:** 2
**Prioridad:** alta

Como persona que organiza una comida
Quiero dividir el total entre los que fuimos
Para saber cuánto paga cada uno

## Criterios de aceptación

1. `dividir 10000 4` muestra cuánto paga cada persona: 2500,00.
2. `dividir 10000 4 --propina 10` suma antes la propina, en porcentaje: 2750,00.
3. Si la división no es exacta, redondea hacia arriba al centavo, así nunca falta plata: `dividir 100 3` muestra 33,34.
4. Rechaza un total o una cantidad de personas que no sea un número mayor que cero, y una propina negativa. El error nombra el dato y el programa termina con código 1.

## Notas técnicas

- Se usa por línea de comandos, sin guardar nada.
```

Los criterios son lo más importante de la historia: de ahí salen los escenarios, el plan y los tests. Uno bueno se puede comprobar mirando el resultado, y dice qué pasa cuando algo está mal.

## 3. Empezar

Abrí Claude Code en la carpeta del proyecto y pedile la historia:

```bash
claude
```

```
/implement-us US-001
```

**Dos clases de permisos.** Claude Code puede preguntar si le permitís crear un archivo o ejecutar un comando: es su protección habitual, y se responde en el momento. Las aprobaciones del kit son otra cosa: aparecen con el cartel 🚫 STOP y se responden con una palabra.

## 4. Responder las preguntas iniciales

Se hacen una vez por proyecto:

| Pregunta | Qué responder en este ejemplo |
| --- | --- |
| Falta el `pom.xml`: nombre del proyecto e identificadores | nombre `Dividir la cuenta`, `groupId` `ar.ejemplo`, `artifactId` `dividir-cuenta` |
| Agregar lo que falte para compilar y probar | confirmá |
| Límites de calidad: complejidad y cobertura | aceptá los sugeridos |
| Dónde están las historias | `docs/user-stories/{US_ID}.md` |
| Si hay un documento de arquitectura | no hay |

El `groupId` identifica a quien hace el programa, y el `artifactId`, al programa.

Después muestra lo que entendió de la historia y propone usar escenarios. Si está bien, respondé `confirmar`.

## 5. Aprobar los escenarios

Claude escribe un ejemplo por cada situación, en un lenguaje que se lee sin saber programar:

```gherkin
Scenario: AC3 — redondea hacia arriba si la división no es exacta
  When ejecuto "dividir 100 3"
  Then veo "33,34"
```

Leé cada uno y preguntate si es lo que pediste. Es el momento más barato para corregir. Las respuestas posibles son tres:

- `aprobar`: sigue.
- `ajustar` y qué cambiar, por ejemplo: `ajustar falta el caso de cero personas`.
- `rechazar`: pregunta el motivo y vuelve atrás.

Un «ok» o un «dale» no alcanzan: vuelve a preguntar. Es a propósito, para que no se apruebe algo sin querer.

## 6. Aprobar el plan

El plan lista las clases que se van a crear, qué hace cada una y qué criterio cubre. No hace falta entender cada detalle. Mirá tres cosas: que aparezcan los cuatro criterios, que no haya piezas que la historia no necesita y que no agregue bibliotecas que no esperabas.

## 7. Dejar que trabaje

Desde acá sigue solo: escribe cada test antes que el código, mide la cobertura, ejecuta los escenarios y controla la calidad. Se detiene únicamente si tiene que apartarse de lo que aprobaste, si algo se comprueba a mano o si no logra corregir una falla.

Si querés parar, escribí `/track-pause`: ese tiempo no se cuenta. Se sigue con `/track-resume`. Si cerraste Claude Code, volvé a abrirlo y repetí `/implement-us US-001`: ofrece retomar donde quedó.

## 8. Aprobar la documentación

Es la última aprobación. Muestra un resumen de todo lo hecho y los cambios en la documentación. Antes de aprobar, podés probar el programa en otra terminal: el `README.md` dice cómo.

## 9. Ver el resultado

| Archivo | Qué tiene |
| --- | --- |
| `docs/reports/US-001-report.md` | el resumen: criterios cumplidos, tests, calidad y tiempo |
| `docs/plans/US-001-plan.md` | el plan, con las tareas marcadas |
| `src/test/resources/features/` | los escenarios |
| `quality/reports/US-001-quality.json` | las mediciones |

El kit no hace *commits*. Guardá el resultado cuando estés conforme:

```bash
git add .
git commit -m "US-001: dividir la cuenta"
```

Antes, comprobá que `.gitignore` tenga `target/` y `.claude/lib/`.

## Cuánto tarda

Depende de la historia y de cuánto tardes en aprobar. Como referencia, tres historias de los ejemplos hechas por una persona llevaron entre 18 y 36 minutos, contando sus aprobaciones.

## Cómo seguir

Escribí `US-002.md` y repetí desde el paso 3. Las preguntas iniciales no vuelven a aparecer. Una idea: que cada persona pague algo distinto. En [Uso diario](uso-diario.md) está lo que conviene saber después de la primera.
