# Guía de diseño: generic-java

**Perfil:** `customizations/generic-java.json` · **Patrón:** ninguno obligatorio

> Este perfil no impone capas: fija reglas mínimas de diseño y de dependencias. Si el proyecto tiene un `architecture_doc`, manda ese documento. Si sigue una arquitectura concreta (hexagonal, por capas), conviene usar el perfil que le corresponde.

## Dependencias permitidas

| Elemento | Puede usar | No puede usar |
|---|---|---|
| Clases con lógica | la biblioteca estándar, bibliotecas declaradas en el `pom.xml`, otros paquetes del proyecto | el punto de entrada, clases de test |
| Clases que usan archivos, red o base de datos | lo mismo, más la biblioteca del recurso | el punto de entrada |
| Punto de entrada (`main` o fachada) | todo lo anterior, para crearlo y conectarlo | — |
| Tests | el proyecto, JUnit, Cucumber, dobles | — |

Los paquetes no forman ciclos: si `a` usa a `b`, `b` no usa a `a`. En un proyecto de varios módulos, Maven ya lo impide entre módulos; dentro de cada uno hay que cuidarlo.

## Reglas

1. **Una clase, una responsabilidad.** Si para describirla hace falta una "y", se divide.
2. **Paquetes por tema, no por tipo técnico:** `reservas`, `pagos`; no `clases`, `utils`, `interfaces`.
3. **Lo mínimo público.** Una clase es `public` solo si la usa otro paquete. Las demás no llevan modificador y quedan dentro del suyo.
4. **Datos inmutables con `record`.** Las validaciones van en su constructor compacto. Las colecciones que recibe se copian con `List.copyOf`.
5. **Las dependencias entran por el constructor** y se guardan en atributos `private final`. La clase no las crea.
6. **La lógica no toca recursos.** Archivos, red, base de datos, azar y hora quedan en clases aparte. La hora se recibe como `java.time.Clock`.
7. **Una interfaz se crea cuando hace falta:** hay dos implementaciones, o la lógica necesita algo que usa un recurso.
8. **Sin `null` en lo público.** Lo que puede faltar devuelve `Optional`; las listas vacías son listas vacías.
9. **Excepciones propias y no comprobadas** (extienden `RuntimeException`) para las reglas del negocio. Conservan la causa si traducen otra excepción.
10. **Composición antes que herencia.** Una clase que no se pensó para heredar es `final`.
11. **Javadoc en todo lo público:** qué hace y qué excepciones lanza. La Fase 8 lo exige.
12. **El punto de entrada es delgado:** interpreta la entrada, delega y muestra el resultado. Es el único que usa `System.out` y `System.exit`.

13. **El formato no depende de la máquina.** `String.format`, `formatted`, `toUpperCase` y `toLowerCase` reciben `Locale.ROOT` si el resultado va a un archivo o lo lee otro programa. Sin eso, `%.2f` da `1.50` en una computadora y `1,50` en otra.

## Anti-patrones

- Una clase `Utils` o `Helper` que junta métodos sin relación.
- `catch (Exception e)` vacío o que solo escribe en pantalla.
- `static` con estado que cambia.
- Un `Optional` como parámetro o atributo.
- `LocalDate.now()` o `new Random()` en medio de la lógica: el test no los puede controlar.
- Una interfaz con una sola implementación que nadie necesita reemplazar.
- Imports con asterisco en el código de producción.

## Cómo verificar

Cada comando debe dar vacío. En un proyecto de varios módulos, corrélo para cada uno, reemplazando `src/main/java` por `{modulo}/src/main/java`:

```bash
# Regla 6: hora y azar sin inyectar
grep -rnE "(LocalDate|LocalDateTime|LocalTime|ZonedDateTime|Instant)\.now\(\)|new Random\(\)" src/main/java
# Anti-patrón: imports con asterisco
grep -rnE "^import .*\.\*;" src/main/java
# Anti-patrón: excepciones silenciadas
grep -rnE "catch \([^)]*\) *\{ *\}" src/main/java
# Regla 13: formato que depende de la máquina (descartá los textos sin decimales)
grep -rnE "String\.format\(\"|\.formatted\(|\.to(Upper|Lower)Case\(\)" src/main/java
# Regla 12: salida por pantalla (descartá el punto de entrada)
grep -rn "System\.out\|System\.exit" src/main/java
```

Las dependencias entre archivos se ven con `.claude/kit edges {US_ID}`.
