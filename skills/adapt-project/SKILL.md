---
name: adapt-project
description: Crea un perfil propio para un proyecto Java que ya existe, cuando ningún perfil del kit describe cómo está organizado.
allowed-tools: Bash(.claude/kit *), Bash(jdeps *)
disable-model-invocation: true
---

# adapt-project

Ajusta `/implement-us` a la arquitectura real de un proyecto. Genera un **perfil propio** (qué piezas tiene el proyecto, en qué carpetas y con qué tests), su **guía de diseño** (cómo se relacionan esas piezas) y un **documento de contexto** con lo que se decidió. Se corre **una vez por proyecto**, después de `kit install` y antes de la primera historia.

**Cuándo usarlo:** si ningún perfil describe el proyecto, o si una historia ya implementada creó archivos en carpetas que no corresponden.

> **📌 Instrucción de ejecución:** Seguí este archivo de arriba a abajo. No cambia el código ni los `pom.xml`: describe lo que hay. Los comandos se corren desde la raíz del proyecto.

`{slug}` es el nombre del proyecto en minúsculas y con guiones, por ejemplo `gestion-turnos`.

---

## Paso 1 🔴 — Verificar que se puede adaptar

1. Comprobá que existe `.claude/config.json` y leé `profile` y `module_layout`.

   > **🚫 STOP — Si no existe,** pedile al usuario que instale el kit con el perfil más parecido. Se cambia en el Paso 5.

2. Comprobá que hay un `pom.xml` en la raíz.

   > **🚫 STOP — Si no hay,** informalo. El kit trabaja con Maven: un proyecto que solo tiene Gradle no se puede adaptar. Si el proyecto está vacío, no hay nada que adaptar: corresponde elegir un perfil del kit.

3. Buscá una adaptación anterior: un archivo `*-custom.json` en `.claude/skills/implement-us/customizations/` o `docs/plans/PROJECT-CONTEXT.md`. Si aparece alguno, preguntá:

   > ⚠️ **Este proyecto ya tiene una adaptación** (perfil `{profile}`).
   > - **[actualizar]**: se repite el diagnóstico. El perfil, la guía y el contexto actuales se copian a `*.prev` antes de cambiarlos.
   > - **[cancelar]**: no se cambia nada.

   Esperá una de las dos respuestas.

---

## Paso 2 🔴 — Diagnosticar

Averiguá todo esto **sin preguntar nada todavía**. No leas `target/`.

1. **Documentación.** Leé, si existen, `CLAUDE.md`, `README.md`, `ARCHITECTURE.md`, `docs/architecture*.md` y el registro de decisiones (`docs/adr/`, `docs/decisiones/` u otra carpeta). Lo que declaran ahorra preguntas; comprobá que el código lo cumpla.
2. **Módulos.** Leé `<modules>` del `pom.xml` de la raíz y el `pom.xml` de cada módulo: qué contiene y de qué otros módulos depende. Si no hay `<modules>`, el proyecto tiene uno solo.
3. **Versión de Java:** `maven.compiler.release`, `maven.compiler.target` o `java.version` en el `pom.xml`. Si es menor que 21, la guía no puede pedir lo que esa versión no tiene.
4. **Paquetes.** Listá los paquetes de `src/main/java` de cada módulo y cuántas clases tiene cada uno. Distinguí si se dividen por tema (`turnos`, `pacientes`), por capa (`domain`, `web`) o de las dos formas. Leé dos o tres clases de cada tipo.
5. **Dependencias reales entre paquetes.** Compilá con `./mvnw -q -DskipTests compile` (o `mvn`, si el proyecto no trae `mvnw`) y ejecutá, con el paquete base del proyecto y las carpetas `target/classes` de todos sus módulos, separadas por espacios al final y por `:` en `-cp`:

   ```bash
   jdeps --multi-release 21 -verbose:package -filter:none -e 'com\.acme\..*' -cp core/target/classes:web/target/classes core/target/classes web/target/classes
   ```

   Cada línea `a -> b` dice que el paquete `a` usa a `b`. Ignorá las que van de un paquete a sí mismo. De acá sale la dirección de las dependencias, y si hay ciclos.

   > **🚫 STOP — Si no compila,** mostrale el error al usuario y esperá a que se resuelva. Si el error nombra archivos de `.claude/`, el proyecto tiene una herramienta que revisa todos los archivos y no solo el código: proponé el cambio que excluye esa carpeta en la configuración de esa herramienta, y aplicalo solo si el usuario lo confirma.

6. **Tests.** Para cada módulo: qué finales de nombre usan (`*Test`, `*Tests`, `*IT`), cuáles levantan recursos o frameworks, qué bibliotecas usan, si hay Cucumber y si alguno controla las capas con ArchUnit. Si un módulo tiene tests en otro lugar, como `src/it`, anotalo.
7. **Convenciones.** Clases base o interfaces que todas las piezas de un tipo cumplen, cómo se nombran, cómo reciben sus dependencias, qué excepciones usan, en qué idioma están los nombres y el Javadoc.
8. **Registro.** Qué hay que tocar para que una pieza nueva funcione: una lista, `META-INF/services`, una clase de configuración, un `pom.xml`.
9. **Historias de usuario:** en qué carpeta están, si están en el repositorio.

Después leé `profile_metadata.description`, `component_structure` y la guía de cada perfil de `.claude/skills/implement-us/customizations/` que se parezca, y elegí el más cercano. Si ninguno se parece, es `generic-java`. Para comparar sus rutas con las del proyecto, ejecutá:

```bash
.claude/kit profile {perfil}
```

Cada aviso «ninguna carpeta coincide con…» es una ruta que ese perfil usaría y el proyecto no tiene. Si el perfil no es el que está activo, el comando informa además un error que lo dice: no importa acá. Que no haya avisos no prueba que el perfil sirva: `generic-java` coincide con casi cualquier proyecto y no dice nada de sus capas.

Presentale el resumen al usuario:

```
📋 Diagnóstico de {proyecto}

Módulos:       {cuáles y para qué}
Paquetes:      {por tema, por capa o las dos}
Dependencias:  {dirección comprobada; ciclos, si hay}
Tests:         {nombres, bibliotecas, dónde}
Convenciones:  {clases base, nombres, registro}
Historias:     {carpeta o "no encontradas"}

Perfil más cercano: {perfil}, porque {motivo}
No describe:        {lo que ese perfil diría mal o no diría}
```

**Si «No describe» queda vacío, no hace falta un perfil propio.** Un tipo de pieza que el proyecto todavía no usó no cuenta como diferencia. Decílo, indicá el comando `.claude/kit install --profile {perfil}` con su `--modules`, si el perfil lo pide, y terminá acá.

---

## Paso 3 🔴 — Preguntar lo que falta

Preguntá en un solo mensaje, y **solo** lo que el diagnóstico no pudo resolver. Lo que sí resolvió ya está en el resumen y el usuario lo puede corregir. Candidatas:

1. Qué patrón sigue el proyecto, si el código admite más de una lectura.
2. Si algo que el código hace es la regla o una excepción. Por ejemplo, un ciclo entre dos paquetes, o un paquete que no se parece a los demás.
3. Clases base o convenciones que las piezas nuevas tienen que respetar y no se ven en el código.
4. Dónde están las historias de usuario, si no aparecieron.

No preguntes por la herramienta de calidad ni por los umbrales: los resuelve la Fase 0 de `/implement-us` y viven en `softwarelimpio.toml`. Tampoco por los nombres de los tests: el kit distingue los tipos por el final `*Test`, `*IT` y `*BddTest`, y el perfil no puede cambiarlo. Si el proyecto usa otros, anotalo en el contexto: la Fase 0 ofrece cambiarlos.

No avances con puntos sin resolver.

---

## Paso 4 — Generar los archivos

**Nunca edites un perfil ni una guía del kit:** la próxima actualización fallaría, o los pisaría. Escribí solo lo que comprobaste en el código o te confirmó el usuario. Una regla inventada se repite como error en todas las historias.

### 4.1 Perfil

Copiá el perfil más cercano a `.claude/skills/implement-us/customizations/{slug}-custom.json` y adaptalo:

| Clave | Qué poner |
|---|---|
| `profile_metadata` | `name` igual al nombre del archivo, `display_name`, `description` y `target_stack` del proyecto real, y `based_on` con el perfil de origen |
| `variables` | `architecture_pattern.default`, y las variables que usen las rutas |
| `module_layouts` | Si el proyecto tiene **un solo módulo**, borrala. Si tiene varios, dejá una sola opción, `actual`, y `"suggested": "actual"`. En `modules`, la carpeta de cada capa; en `module_dependencies`, qué módulos usa cada uno, según los `pom.xml` |
| `component_structure` | Un elemento por cada **tipo de pieza que ya existe** en el proyecto, con su descripción, su `layer`, su `base_path`, sus archivos y sus tests. Escribí el paquete base real en lugar de `{paquete}`. Borrá los tipos que el proyecto no usa |
| `implementation_order` | Los tipos de pieza, de la que no depende de ninguna a la que depende de todas |
| `test_framework_config` | Dejá `runner` y `naming`. Si un test con ArchUnit ya controla las capas, poné el nombre de su clase en `architecture_test`. Si no hay y el proyecto respeta sus capas, poné `ArquitecturaTest`: la Fase 0 propone crearlo con las reglas de la guía. Si no hay capas, borrá la clave |
| `bdd_config` | `entry_point`: por dónde entra un usuario o un programa externo |
| `quality_gates` | Los sugeridos por el perfil de origen, salvo que el proyecto ya fije los suyos |
| `integration_checklist` | Lo que encontraste como registro: qué hay que tocar para que una pieza nueva funcione |
| `design_guide` | `guides/{slug}-custom.md` |

Si las rutas dependen del módulo, empezalas con `{modulo}/`. `/implement-us` lo reemplaza por el de la capa (`layer`), así que cada `layer` tiene que figurar en `modules`. Si el mismo tipo de pieza está en varios módulos, usá una variable: `"agente": "{agente}"` en `modules`, y `{agente}` explicada en `variables`.

### 4.2 Guía de diseño

Creá `.claude/skills/implement-us/guides/{slug}-custom.md` con las mismas secciones que la guía del perfil de origen, y este contenido:

- **Estructura:** los módulos y paquetes reales, y para qué es cada uno.
- **Dependencias permitidas:** la tabla que muestra `jdeps`, corregida por lo que respondió el usuario.
- **Reglas:** las que el código ya cumple, con el nombre de una clase del proyecto que sirva de ejemplo.
- **Tests:** qué se prueba, cómo y dónde.
- **Anti-patrones:** solo los que contradicen una de las reglas anteriores.
- **Cómo verificar:** comandos que controlan las reglas. **Corré cada uno:** si uno marca algo en el código actual, la regla está mal o es una deuda. Decidí cuál de las dos antes de seguir.
- **Test de las capas,** solo si el perfil define `architecture_test` y esa clase todavía no existe: en qué módulo va, qué reglas controla y qué plantilla de `.claude/templates/architecture/` sirve de punto de partida.

Borrá «Preparar un proyecto nuevo»: este ya existe.

### 4.3 Contexto del proyecto

Creá `docs/plans/PROJECT-CONTEXT.md`. En la Fase 0 de `/implement-us`, prevalece sobre el perfil.

```markdown
# Contexto de {proyecto}

Generado por `/adapt-project` el {fecha}.

- **Perfil:** {slug}-custom, basado en {perfil de origen}

## Arquitectura real
{módulos, paquetes y dirección de las dependencias}

## Decisiones
{cada pregunta del Paso 3 con su respuesta; "ninguna" si no hubo}

## Diferencias con el perfil de origen
{qué no describía y cómo quedó}

## Lo que el código todavía no cumple
{ciclos, nombres de tests, excepciones a las reglas; "nada" si no hay}
```

---

## Paso 5 🔴 — Activar y validar

Ejecutá, sin `--modules` si el proyecto tiene un solo módulo:

```bash
.claude/kit install --profile {slug}-custom --modules actual
```

```bash
.claude/kit profile {slug}-custom
```

El primero deja el perfil en `.claude/config.json`. El segundo comprueba que el perfil está completo, que la guía existe, que cada capa tiene su módulo y que cada ruta coincide con una carpeta del proyecto.

- **Errores (❌):** corregilos y repetí los dos comandos. No sigas con errores.
- **«ninguna carpeta coincide con…»:** todas las piezas salieron del código, así que la ruta está mal escrita. Corregila.

Si `CLAUDE.md` nombra el perfil anterior, actualizá esas líneas: `kit install` no modifica un `CLAUDE.md` que ya existe.

Después probalo contra el código: elegí una clase real de cada tipo de pieza y comprobá que su ruta y la de su test son las que da el perfil. Si una no coincide, corregí el perfil.

---

## Paso 6 🔴 — Aprobación

> **🚫 STOP — Esperá la respuesta del usuario.**
>
> ```
> ✅ Proyecto adaptado
>
> Perfil:     .claude/skills/implement-us/customizations/{slug}-custom.json
> Guía:       .claude/skills/implement-us/guides/{slug}-custom.md
> Contexto:   docs/plans/PROJECT-CONTEXT.md
> Piezas:     {tipo: una clase real de ejemplo, por cada una}
> Diferencias con {perfil de origen}: {en tres líneas}
> Pendiente:  {lo que el código no cumple, o "nada"}
> ```
>
> - **[aprobar]** para dar la adaptación por terminada
> - **[ajustar {indicación}]** para corregir el perfil, la guía o el contexto
> - **[rechazar]** para volver al Paso 2

Cualquier otra respuesta no es una aprobación: preguntá cuál de las tres corresponde. Al aprobar, informá que el próximo paso es `/implement-us` con la primera historia, y que los tres archivos se suben al repositorio con el resto del proyecto.

---

## ✅ Checklist de salida

- [ ] Las dependencias salieron de `jdeps`, no de suponerlas por los nombres
- [ ] Solo se preguntó lo que el diagnóstico no pudo resolver
- [ ] Cada tipo de pieza del perfil tiene una clase real que lo cumple
- [ ] Los comandos de «Cómo verificar» se corrieron sobre el código actual
- [ ] `.claude/kit profile {slug}-custom` terminó sin errores ni avisos de rutas
- [ ] No cambió ningún archivo del código ni ningún `pom.xml`. Lo único ajeno a la adaptación es lo que el usuario haya confirmado en el Paso 2
- [ ] El usuario respondió **[aprobar]**
