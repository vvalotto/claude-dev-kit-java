# Software de terceros

`kit.jar` incluye estas bibliotecas. Las licencias y los avisos que trae cada una están dentro del archivo, en `META-INF/licenses/`. picocli no trae el texto de la suya: es la misma Apache 2.0 que está en la carpeta de `jackson-core`.

| Biblioteca | Para qué | Licencia |
| --- | --- | --- |
| [picocli](https://github.com/remkop/picocli) | Leer los comandos y las opciones | Apache 2.0 |
| [jackson-databind](https://github.com/FasterXML/jackson-databind) | Leer y escribir JSON | Apache 2.0 |
| [jackson-core](https://github.com/FasterXML/jackson-core) | Parte de Jackson. Incluye código de FastDoubleParser, jsoniter-scala y xjb | Apache 2.0 y MIT |
| [jackson-annotations](https://github.com/FasterXML/jackson-annotations) | Parte de Jackson | Apache 2.0 |
| [jackson-dataformat-toml](https://github.com/FasterXML/jackson-dataformats-text) | Leer `softwarelimpio.toml`. Usa la gramática de TOML y JFlex | Apache 2.0, MIT y BSD de 3 cláusulas |
| [Maven Wrapper](https://github.com/apache/maven-wrapper) | `mvnw` y `mvnw.cmd`, que el kit copia en los proyectos que no tienen Maven | Apache 2.0 |

`kit install` descarga aparte CodeGuard, de [Software Limpio para Java](https://github.com/vvalotto/software_limpio_java). No viene dentro de `kit.jar`.

Las bibliotecas que usan los ejemplos y las plantillas de `pom.xml` las descarga Maven en cada proyecto. El kit no las distribuye.
