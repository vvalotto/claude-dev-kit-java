# Fase 5: Tests de Integración

**Objetivo:** Verificar que las clases del proyecto **se usan correctamente entre sí**: que lo que el llamador supone del colaborador es lo que el colaborador hace realmente.

> **📌 Instrucción de ejecución:** Seguir este archivo de arriba a abajo, en el orden en que aparecen los pasos. No saltar ni reordenar.

**Principios**

- Un test unitario sustituye al colaborador por un doble, así que pasa aunque el colaborador real tenga otra firma, otro tipo de retorno o lance otra excepción. La integración detecta ese desvío de contrato: llama al colaborador **real**.
- La unidad de diseño es la **arista de dependencia** `A → B` (el archivo A usa al archivo B, estén o no en el mismo módulo Maven). Cada arista entre archivos propios necesita su test.
- El código propio se integra **real**. Solo se sustituye el **borde externo**: red, servicios de terceros, reloj, azar. La base de datos es del mismo tipo que la de producción, que arrancan los tests; los archivos, una carpeta temporal de JUnit (`@TempDir`).
- Que la dependencia exista y respete la dirección de dependencias es un chequeo **estático** (Fase 3 y guía de diseño), no esta fase.

---

## Paso 1 🔴 — Verificar precondiciones

```bash
.claude/kit plan {US_ID} --criteria {M} --complete
.claude/kit test unit
ls docs/plans/{US_ID}-test-design.md
```

Si alguno falla, **no avances**: volvé a la Fase 3 o a la Fase 4 según corresponda. (`{M}` es la cantidad de criterios de aceptación de la HU.)

---

## Paso 2 🔴 — Iniciar tracking

```bash
.claude/kit track start-phase 5 "Tests de Integración"
```

---

## Paso 3 — Cargar el contexto de testing

Leé:

1. `docs/plans/{US_ID}-context.md`: `profile`.
2. El perfil `.claude/skills/implement-us/customizations/{profile}.json`:
   - `component_structure`: qué componentes tienen test `integration` en `test_files`, y con qué nombre;
   - `integration_checklist`, si existe.
3. La guía de diseño (`design_guide`): reglas de dirección de dependencias y sus comandos de verificación.
4. `docs/plans/{US_ID}-test-design.md`: los casos marcados `pasa a Fase 5` en la Fase 4.

---

## Paso 4 🔴 — Obtener las aristas de dependencia

```bash
.claude/kit edges {US_ID}
```

Compila el proyecto, lee las clases de los archivos que lista el plan y muestra:

- las **dependencias entre archivos del proyecto** (`` `…/Agenda.java` → `…/Reservas.java` ``), de la US o ya existentes;
- los **bordes externos** por archivo: bibliotecas y clases de Java con efectos (archivos, red, base de datos).

No ve llamadas como `LocalDate.now()` ni las constantes que el compilador copia. Para la hora y el azar, usá los comandos de la guía de diseño.

Revisá cada arista contra las reglas de dependencia de la guía de diseño (sus comandos de verificación). Una arista prohibida es un **defecto de implementación**: reabrí la tarea (`- [ ] T{n}`) y volvé a la Fase 3. Si el comando informa un archivo listado que no existe, también.

---

## Paso 5 — Diseñar los casos de integración

Agregá la sección `## Integración` a `docs/plans/{US_ID}-test-design.md` con **una fila por arista propia**:

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `reservas/src/main/java/club/Agenda.java` → `reservas/src/main/java/club/ReservasEnArchivo.java` | firma, tipos de entrada y salida, efecto observable | excepción que B declara en su contrato y A debe manejar | reloj | AC1 |

- **Rutas:** copialas tal como las muestra `kit edges`, cada una entre acentos graves. El Paso 8 las busca así.
- **Agrupar:** una fila puede tener varios destinos del mismo origen, si comparten el test o el motivo del `n/a`: `` `A` → `B`, `C` ``. En un proyecto por capas la mayoría de las aristas son así.
- **Aristas hacia datos:** si B solo guarda datos (`record` sin lógica, `enum`, excepción, interfaz), el test de otra arista ya la recorre. Poné la fila con `n/a — {motivo}`, por ejemplo `n/a — B es un record; lo cubre AgendaReservasIT`.
- **Aristas que un test unitario ya recorre:** si B es una clase propia sin recursos externos y el test unitario de A la usa **real**, sin doble, no hace falta repetirlo. Escribí `n/a — {A}Test ya usa {B} real`. Comprobalo en el código del test; si ahí B es un doble, la arista necesita su caso.
- **Mínimo por arista, en los demás casos:** un caso feliz y un caso de falla. La falla es una excepción declarada en el contrato de B, o una salida inválida o vacía de B. Si ninguna aplica, escribí `n/a — {motivo}`.
- **Casos `pasa a Fase 5`** de la Fase 4: agregalos como filas. Si el caso ejercita un borde externo y no una arista propia, usá `{origen} → borde:{nombre}` y verificá que el origen maneja la falla del borde.
- **Cobertura de componentes:** todo componente que el perfil ubica en integración (los que usan archivos, red o base de datos, y el punto de entrada) aparece en al menos una fila.

---

## Paso 6 — Escribir los tests

Escribilos en `{modulo}/src/test/java`, en el módulo y paquete de A, con la plantilla `.claude/templates/testing/IntegrationTest.java.tpl`. El nombre sale de `test_files` del perfil: algunos piden una clase por arista (`{Origen}{Destino}IT.java`) y otros, una por componente (`{Nombre}IT.java`), que reúne sus aristas. El módulo de A ya depende del de B, así que el test compila sin tocar el `pom.xml`.

- Las clases propias, **reales**; sin dobles entre ellas.
- Base de datos: la plantilla `.claude/templates/testing/DatabaseIT.java.tpl`, que también dice qué agregar al `pom.xml`. Incluí un caso con dos copias leídas a la vez y guardadas una después de la otra: un doble en memoria no muestra ese problema.
- Bordes externos: una base real para los datos, `@TempDir` para archivos, doble para red, terceros y reloj.
- Si hay que esperar algo, esperá el evento o la condición con un tiempo límite; nunca con `Thread.sleep`.
- Cada test es independiente de los demás: crea y **limpia** lo que usa (`@BeforeEach`, `@AfterEach`) (base, archivos, hilos).
- Determinísticos: sin orden implícito, sin dependencia de la hora ni de la red real.
- El nombre termina en `IT`: si no, `kit test integration` no lo ejecuta.
- Aserciones sobre resultados y efectos observables del contrato, no sobre atributos privados.

---

## Paso 7 🔴 — Ejecutar

```bash
.claude/kit test integration
.claude/kit test unit
```

No corras `kit test all` todavía si la US lleva BDD: incluye sus escenarios, que fallan hasta que la Fase 6 escriba los pasos. No los adelantes acá.

Corré **dos veces seguidas**: el resultado debe ser idéntico. Un test que cambia entre corridas es inestable y se corrige antes de seguir. No se corre en paralelo cuando hay base de datos compartida. No hay umbral de cobertura en esta fase: la miden la Fase 4 y la Fase 7.

---

## Paso 8 🔴 — Comprobar la tabla

```bash
.claude/kit edges {US_ID} --check
```

Falla si alguna arista propia no tiene fila en `## Integración`. Corregí la tabla y volvé a ejecutarlo.

---

## Paso 9 — Informar el resultado

Mostrale al usuario, sin esperar respuesta:

- la cantidad de tests de integración y de tests unitarios;
- las aristas con `n/a` y su motivo;
- la ruta de `docs/plans/{US_ID}-test-design.md`, donde está la tabla completa.


---

## ✅ Checklist de Salida

- [ ] `kit edges {US_ID} --check` pasó sin errores.
- [ ] `kit test integration` y `kit test unit` pasan, y dos corridas seguidas dan el mismo resultado.
- [ ] Cada arista propia tiene un caso feliz y uno de falla (o `n/a` con motivo).
- [ ] Ningún test de integración sustituye código propio por un doble.

Si algún ítem queda sin marcar, no cierres la fase.

---

## 🚫 Si un test falla — Protocolo de recuperación

1. Leé el output completo del error; no asumas la causa.
2. Identificá dónde está el problema:
   - **Contrato roto entre clases** (el llamador espera otra cosa que lo que el colaborador hace): decidí cuál de los dos tiene razón según el contrato del plan. Si es el código, reabrí la tarea (`- [ ] T{n}`) y volvé a la Fase 3; si es el contrato, volvé a la Fase 2.
   - **Test mal escrito** (no limpia lo que crea, borde mal sustituido): corregilo en esta fase.
3. Volvé a ejecutar el Paso 7. No avances hasta que todo pase.
4. Si tras 2 intentos de corrección sigue fallando, informá al usuario antes de continuar.

---

## Paso 10 🔴 — Cerrar tracking

```bash
.claude/kit track end-phase 5
```

Informá en una línea: `✅ Fase 5 completa: {N} aristas, {K} tests de integración`. Devolvé el control al orquestador (`SKILL.md`), que decide la próxima fase.

---

**Fase anterior:** [Fase 4: Tests Unitarios](./phase-4-unit-tests.md)
**Siguiente fase:** [Fase 6: Validación BDD](./phase-6-bdd-validation.md)
