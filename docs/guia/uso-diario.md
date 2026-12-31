# Uso diario

## Escribir una buena historia

La historia va en un archivo de `docs/user-stories/`, o en GitHub Issues o Jira si Claude Code tiene acceso. Necesita un título y criterios de aceptación numerados; los puntos y la prioridad son opcionales.

| En lugar de… | Escribí… |
| --- | --- |
| «Valida los datos» | «Un email sin `@` se rechaza, y el error nombra el dato» |
| «Es rápido» | «Con 10.000 filas responde en menos de 2 segundos» |
| «Maneja errores» | «Si el archivo no existe, lo dice y termina con código 1» |
| «Guarda la reserva» | «Después de cerrar y volver a abrir, la reserva sigue ahí» |

Entre tres y ocho criterios suele estar bien. Con más, probablemente son dos historias.

## Las diez fases

| Fase | Qué hace | Qué hacés vos |
| --- | --- | --- |
| 0. Contexto | revisa las herramientas y lee la historia | confirmar lo que entendió |
| 1. Escenarios | escribe un ejemplo por situación | **aprobar** |
| 2. Plan | lista las piezas y qué criterio cubre cada una | **aprobar** |
| 3. Código | tarea por tarea, con el test primero | — |
| 4. Tests unitarios | completa los casos que faltan según la cobertura | — |
| 5. Tests de integración | prueba las piezas juntas | — |
| 6. Escenarios en marcha | los ejecuta contra el programa | solo si algo se comprueba a mano |
| 7. Calidad | mide complejidad, cobertura y problemas del código | solo si algo no se pudo corregir |
| 8. Documentación | actualiza README, `CHANGELOG.md` y comentarios | **aprobar** |
| 9. Reporte | resume todo y cierra la medición | — |

Si una historia no cambia lo que hace el programa, como un reordenamiento interno, la Fase 0 propone saltear los escenarios (fases 1 y 6).

**Volver atrás es normal.** Si una fase descubre que el plan estaba incompleto, vuelve a corregirlo y te pide aprobar solo lo que cambió. Después de dos intentos sin éxito, se detiene y te explica.

## Ajustar los límites de calidad

Están en `softwarelimpio.toml`, en la raíz del proyecto:

```toml
[codeguard]
max_cyclomatic_complexity = 10

[claude-dev-kit]
min_coverage = 90
```

- **Complejidad ciclomática:** cuántos caminos distintos tiene un método. Con más de 10, suele costar entenderlo y probarlo.
- **Cobertura:** qué porcentaje del código ejecutan los tests.

El kit mide solo los archivos de la historia. Si una clase no puede cumplir un límite por un buen motivo, respondé `aceptar excepción`, la métrica y el motivo: queda escrito en el reporte. No conviene bajar el límite de todo el proyecto por un caso.

## Medir el tiempo

| Comando | Qué muestra o hace |
| --- | --- |
| `/track-status` | la fase en curso |
| `/track-pause` y `/track-resume` | parar y seguir la medición |
| `/track-report US-001` | el tiempo de cada fase y tarea |
| `/track-history` | todas las historias medidas |

El kit mide tiempo real y no hace estimaciones. La espera de tus aprobaciones se cuenta, salvo que pauses.

## Apartarse del perfil

- **Por algo puntual,** como otra carpeta para los datos: escribilo en `docs/plans/PROJECT-CONTEXT.md`. Vale más que el perfil.
- **Porque el proyecto se organiza de otra forma:** `/adapt-project` crea un perfil propio.

No edites los archivos de `.claude/skills` que trae el kit: la próxima actualización los nombraría como un conflicto.

## Trabajar en equipo

- Subí a Git los artefactos de cada historia. Sirven para revisar: el plan dice qué se quiso hacer y el reporte, qué se hizo.
- En una revisión, empezá por los escenarios y el plan. Después, el código.
- `./mvnw verify` corre todos los tests sin Claude Code ni el kit. Es lo que conviene poner en la integración continua.
- Una historia por rama evita que dos personas choquen en `CHANGELOG.md` y `README.md`.

## Usar los comandos sin Claude

Las fases usan un programa que también podés correr vos, desde la raíz del proyecto:

```bash
.claude/kit tools
.claude/kit test unit
.claude/kit coverage US-001
.claude/kit quality US-001
.claude/kit --help
```

`quality` escribe el informe de la historia de nuevo. Los demás no cambian nada del proyecto.
