# Instalación

## Qué hace falta

| Qué | Cómo comprobarlo |
| --- | --- |
| Java 21 o posterior, el paquete completo (JDK) | `javac -version` |
| [Claude Code](https://code.claude.com/docs) | `claude --version` |
| Git, recomendado | `git --version` |
| Conexión a internet | la primera vez se descargan CodeGuard, Maven y las bibliotecas |

Si falta Java, se puede descargar de [Adoptium](https://adoptium.net). Maven, el programa que compila y corre los tests, no hace falta instalarlo: cada proyecto trae un archivo, `mvnw`, que lo descarga.

El kit se probó en macOS y Linux. En Windows no se probó; el camino más parecido es WSL, el Linux que se instala dentro de Windows.

## Instalar el kit en un proyecto

1. Descargá `kit.jar` de la [última versión](https://github.com/vvalotto/claude-dev-kit-java/releases/latest) y guardalo donde quieras. Sirve para todos tus proyectos.
2. En una terminal, entrá a la carpeta del proyecto. Puede estar vacía.
3. Ejecutá, con la ruta donde lo guardaste:

   ```bash
   java -jar ruta/a/kit.jar install
   ```

4. Elegí el perfil. [Esta tabla](README.md#qué-perfil-elegir) ayuda a decidir. Algunos perfiles preguntan también cómo dividir el proyecto en módulos: Enter elige lo sugerido.

Termina así:

```
✅ Kit instalado en .claude
   Perfil: Java genérico
   Se creó CLAUDE.md
⚠️  el proyecto todavía no tiene pom.xml
Para comprobar las herramientas: .claude/kit tools
```

El aviso sobre `pom.xml`, el archivo que describe el proyecto para Maven, aparece si la carpeta está vacía. No hay que hacer nada: la primera historia lo crea.

Para no responder preguntas, se indican en el comando: `install --profile spring-rest`. Con `--dry-run` muestra qué haría, sin cambiar nada.

## Qué se instala

Todo queda en la carpeta `.claude` del proyecto. No cambia nada fuera de ella, salvo `CLAUDE.md`, que crea si no existe.

| Archivo | Para qué | ¿Se sube a Git? |
| --- | --- | --- |
| `.claude/config.json` | el perfil elegido | sí |
| `.claude/skills/` y `.claude/templates/` | las instrucciones que sigue Claude y las plantillas | sí |
| `.claude/tracking/` | el tiempo de cada historia | sí |
| `.claude/kit` | el comando que usan las fases | sí |
| `.claude/lib/` | los programas, unos 25 MB | no |
| `.claude/kit-local.md` | [tus ajustes](uso-diario.md#ajustar-el-kit-solo-para-vos), si lo creás | no |
| `.claude/.gitignore` | deja afuera los dos anteriores | sí |
| `CLAUDE.md` | orientación para Claude Code | sí |

Quien clona el proyecto ejecuta una vez `java -jar ruta/a/kit.jar install`. No pregunta nada, porque lee `config.json`. Tiene que ser la misma versión que figura ahí; si no, lo avisa y no cambia nada.

## En un proyecto que ya existe

Antes de instalar, guardá tus cambios en Git: así ves con claridad qué agregó el kit.

- **El proyecto tiene que usar Maven.** Con Gradle, el kit no funciona.
- **Los nombres de los tests importan.** El kit reconoce `*Test` (unitarios), `*IT` (integración) y `*BddTest` (escenarios). Si los tuyos terminan en `*Tests`, la primera historia lo avisa y ofrece cambiarlos.
- **Faltantes en el `pom.xml`.** La primera historia propone lo que falte, como la medición de cobertura, y espera tu confirmación.

Si la organización del código no se parece a ningún perfil, instalá el más parecido y, dentro de Claude Code, escribí:

```
/adapt-project
```

Estudia los módulos, los paquetes y las dependencias reales, te muestra un diagnóstico y pregunta lo que no puede deducir. Con eso crea un perfil para ese proyecto. No cambia el código.

## Actualizar

Descargá el `kit.jar` nuevo y repetí `java -jar ruta/a/kit.jar install` en el proyecto. Conserva el perfil, los tiempos, los perfiles propios y los ajustes personales.

En un equipo, una persona actualiza y sube el cambio. Los demás bajan el cambio y ejecutan `install` con el mismo `kit.jar`.

Si alguien modificó un archivo del kit, no instala nada y los nombra. Con `--force` los reemplaza, y esos cambios se pierden.

## Desinstalar

Borrá de `.claude` lo que instaló el kit: `kit`, `lib`, `templates`, `config.json` y, en `skills`, las carpetas `implement-us`, `adapt-project` y las que empiezan con `track-`. `.claude/tracking/` tiene los tiempos medidos: borrala solo si no los necesitás. El código, los tests y la documentación de las historias no dependen del kit.
