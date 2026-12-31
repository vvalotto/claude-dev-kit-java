# Problemas frecuentes

| Qué ves | Por qué | Qué hacer |
| --- | --- | --- |
| `UnsupportedClassVersionError` al instalar | Java es anterior a la versión 21 | Instalá Java 21 y abrí otra terminal. `java -version` muestra cuál se usa |
| `Nadie respondió. Indicá --profile` | el comando corrió donde no se puede escribir, por ejemplo en un script | Agregá `--profile` y, si lo pide, `--modules` |
| No descarga CodeGuard | no hay conexión, o la red de la empresa la bloquea | Descargá [`codeguard.jar`](https://github.com/vvalotto/software_limpio_java/releases/download/v0.1.0/codeguard.jar) con el navegador e indicá `--codeguard ruta/al/archivo` |
| `archivo(s) tienen cambios que no son del kit` | alguien editó un archivo del kit | Guardá una copia de esos cambios y repetí con `--force` |
| `Falta el programa del kit en este proyecto` | clonaste el proyecto, y `.claude/lib/` no se sube a Git | `java -jar ruta/a/kit.jar install` |
| `/implement-us` no aparece en Claude Code | se abrió en otra carpeta, o antes de instalar el kit | Cerralo y volvé a abrirlo en la raíz del proyecto |
| `No hay un pom.xml` | el proyecto está vacío | Nada: la primera historia lo crea |
| Hay tests que no se ejecutan | el nombre de la clase no termina en `Test`, `IT` ni `BddTest` | Cambiale el nombre |
| Falla `ArquitecturaTest` | una clase usa algo que su capa no permite | Corregí la clase, no la regla. El mensaje dice cuál es y por qué |
| El proyecto dejó de compilar después de instalar, y el error nombra `.claude/` | una herramienta del proyecto revisa todos los archivos | Excluí `.claude/` en la configuración de esa herramienta |
| `Port 8080 was already in use` | otra aplicación usa ese puerto, quizás la misma en otra terminal | Cerrala, o usá otro puerto como indica el tutorial |
| La historia quedó a medias | se cerró Claude Code | Repetí `/implement-us US-XXX` y respondé `retomar` |
| Responde «cuál de las tres opciones» | esperaba una aprobación | Escribí `aprobar`, `ajustar` y qué cambiar, o `rechazar` |

## Si nada de esto alcanza

`.claude/kit tools` revisa las herramientas y dice qué falta. Si el problema es del kit, contalo en [GitHub](https://github.com/vvalotto/claude-dev-kit-java/issues) con el comando, el mensaje completo y lo que responde `.claude/kit --version`. Es un sitio público: no incluyas datos ni código privados.
