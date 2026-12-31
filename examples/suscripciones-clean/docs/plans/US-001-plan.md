# Plan de Implementación: US-001 - Alta y baja de suscripciones

## Información de la Historia

**US:** US-001
**Título:** Alta y baja de suscripciones
**Prioridad:** alta
**Puntos:** 5
**Perfil:** clean-architecture-bc
**Patrón:** clean-architecture

## Resumen

**Como** administrador del servicio
**Quiero** dar de alta y de baja suscripciones
**Para** controlar quién accede y con qué plan

## Diseño

- **Una suscripción por email la asegura la base,** con una restricción. Comprobarlo antes en el caso de uso no alcanza: dos altas a la vez no se verían. El repositorio traduce ese error.
- **Cancelar es un cambio condicionado:** se guarda la baja solo si todavía no tenía una. Así, de varias cancelaciones a la vez, vale la primera.
- **El aviso sale después de guardar.** Si falla, el caso de uso no deshace nada y lo informa en su `Output`.
- **El puerto de avisos recibe textos, no la entity:** lo implementa `adapters`, que no conoce las `entities`.
- **Spring aparece solo en `frameworks` y `bootstrap`.** Los casos de uso, el controller y el gateway se prueban sin arrancarlo.

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | Alta con número y aviso | T1, T2, T3, T4, T5, T6, T9, T10, T11, T12 |
| AC2 | Una activa por email | T2, T4, T6, T9, T11 |
| AC3 | Datos inválidos | T1, T2, T6, T11 |
| AC4 | Baja con aviso | T3, T5, T7, T9, T10, T11, T12 |
| AC5 | No existe o ya cancelada | T3, T4, T7, T9, T11 |
| AC6 | Consulta y persistencia | T4, T8, T9, T10, T11, T12 |
| AC7 | Falla el aviso | T5, T6, T7, T10, T12 |

## Tareas

- [x] T1 — Plan (value_object)
  - `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Plan.java`: los planes que existen
  - `suscripciones/entities/src/main/java/servicio/suscripciones/entities/DatoInvalido.java`: error con el nombre del dato
  - Contrato:
    - `Plan Plan.de(String nombre)` — ignora espacios alrededor y mayúsculas; lanza `DatoInvalido` si no existe o es nulo
    - `String Plan.nombre()` — `basico` o `premium`
    - `DatoInvalido(String dato, String motivo)`
  - Cubre: AC1, AC3
- [x] T2 — Email (value_object)
  - `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Email.java`: una dirección válida, en minúsculas
  - Contrato:
    - `Email(String direccion)` — quita los espacios de los extremos y pasa a minúsculas; lanza `DatoInvalido` si es nula o no tiene la forma `usuario@dominio`, sin espacios y con una sola arroba
  - Cubre: AC1, AC2, AC3
- [x] T3 — Suscripcion (entity)
  - `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Suscripcion.java`: el acceso de un email a un plan, con su alta y su baja
  - `suscripciones/entities/src/main/java/servicio/suscripciones/entities/SuscripcionYaCancelada.java`: ya tenía una baja
  - Contrato:
    - `Suscripcion(Long id, Email email, Plan plan, LocalDate alta, LocalDate baja)` — `id` es nulo si no se guardó y `baja`, si está activa
    - `Suscripcion Suscripcion.nueva(Email email, Plan plan, LocalDate alta)` — activa y sin número
    - `void Suscripcion.cancelar(LocalDate fecha)` — lanza `SuscripcionYaCancelada` y conserva la primera fecha
    - `SuscripcionYaCancelada(long id)`
  - Cubre: AC1, AC4, AC5
- [x] T4 — Suscripciones (port)
  - `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Suscripciones.java`: dónde se guardan
  - `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/EmailConSuscripcion.java`: ese email ya tiene una activa
  - Contrato:
    - `Suscripcion Suscripciones.agregar(Suscripcion nueva)` — la devuelve con su número; lanza `EmailConSuscripcion`, también si otra alta llegó antes
    - `Optional<Suscripcion> Suscripciones.buscar(long id)`
    - `void Suscripciones.guardarBaja(Suscripcion cancelada)` — lanza `SuscripcionYaCancelada` si otro la canceló antes
    - `EmailConSuscripcion(String email)`
  - Cubre: AC1, AC2, AC5, AC6
- [x] T5 — Avisos (port)
  - `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Avisos.java`: cómo se avisa
  - `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/AvisoNoEnviado.java`: el aviso no salió
  - Contrato:
    - `void Avisos.alta(String email, String plan)` — lanza `AvisoNoEnviado`
    - `void Avisos.baja(String email)` — lanza `AvisoNoEnviado`
    - `AvisoNoEnviado(Throwable causa)`
  - Cubre: AC1, AC4, AC7
- [x] T6 — DarDeAltaUseCase (use_case)
  - `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/DarDeAltaUseCase.java`: crea la suscripción y avisa
  - Contrato:
    - `DarDeAltaUseCase(Suscripciones suscripciones, Avisos avisos, Clock reloj)`
    - `Output DarDeAltaUseCase.ejecutar(Input pedido)` — `Input(String email, String plan)`, `Output(long id, String email, String plan, LocalDate alta, boolean avisado)`; lanza `DatoInvalido` o `EmailConSuscripcion`, y entonces no avisa
  - Cubre: AC1, AC2, AC3, AC7
- [x] T7 — CancelarUseCase (use_case)
  - `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/CancelarUseCase.java`: da de baja y avisa
  - `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/SuscripcionInexistente.java`: no hay una con ese número
  - Contrato:
    - `CancelarUseCase(Suscripciones suscripciones, Avisos avisos, Clock reloj)`
    - `Output CancelarUseCase.ejecutar(Input pedido)` — `Input(long id)`, `Output(long id, String email, String plan, LocalDate alta, LocalDate baja, boolean avisado)`; lanza `SuscripcionInexistente` o `SuscripcionYaCancelada`, y entonces no avisa
    - `SuscripcionInexistente(long id)`
  - Cubre: AC4, AC5, AC7
- [x] T8 — VerSuscripcionUseCase (use_case)
  - `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/VerSuscripcionUseCase.java`: consulta una
  - Contrato:
    - `VerSuscripcionUseCase(Suscripciones suscripciones)`
    - `Output VerSuscripcionUseCase.ejecutar(Input pedido)` — `Input(long id)`, `Output(long id, String email, String plan, LocalDate alta, LocalDate baja)`; `baja` es nula si está activa; lanza `SuscripcionInexistente`
  - Cubre: AC6
- [x] T9 — SuscripcionesJpa (repository)
  - `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionModel.java`: una fila de la tabla
  - `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionJpaRepository.java`: consultas a la tabla
  - `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionesJpa.java`: cumple el contrato de T4
  - `suscripciones/frameworks/src/main/resources/db/migration/V1__crear_suscripciones.sql`: la tabla, con una sola activa por email
  - Contrato: ninguno — el de `Suscripciones`, en T4
  - Cubre: AC1, AC2, AC4, AC5, AC6
- [x] T10 — Adaptadores (controller)
  - `suscripciones/adapters/src/main/java/servicio/suscripciones/adapters/gateways/AvisosEnArchivo.java`: agrega una línea por aviso; cumple el contrato de T5
  - `suscripciones/adapters/src/main/java/servicio/suscripciones/adapters/controllers/SuscripcionController.java`: arma el pedido de cada caso de uso y la respuesta
  - Contrato:
    - `AvisosEnArchivo(Path archivo)`
    - `SuscripcionController(DarDeAltaUseCase alta, CancelarUseCase cancelar, VerSuscripcionUseCase ver)`
    - `Resultado SuscripcionController.crear(String email, String plan)` — `Resultado(Ficha suscripcion, boolean avisado)`
    - `Resultado SuscripcionController.cancelar(long id)`
    - `Ficha SuscripcionController.ver(long id)` — `Ficha(long id, String email, String plan, String estado, LocalDate alta, LocalDate baja)`; `estado` es `activa` o `cancelada`
  - Cubre: AC1, AC4, AC6, AC7
- [x] T11 — SuscripcionRouter (router)
  - `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/web/SuscripcionRouter.java`: las rutas
  - `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/web/AltaRequest.java`: los datos de un alta
  - `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/web/SuscripcionErrors.java`: de cada excepción a su código
  - Contrato:
    - `POST /api/suscripciones` — 201 con `Location`; 400 si un dato no es válido; 409 si ya tiene una activa
    - `POST /api/suscripciones/{id}/cancelacion` — 200; 404 si no existe; 409 si ya estaba cancelada
    - `GET /api/suscripciones/{id}` — 200; 404 si no existe
  - Cubre: AC1, AC2, AC3, AC4, AC5, AC6
- [x] T12 — Integración: SuscripcionesConfig (bootstrap)
  - `bootstrap/src/main/java/servicio/bootstrap/SuscripcionesConfig.java`: crea los casos de uso, el gateway y el controller
  - `bootstrap/src/main/java/servicio/bootstrap/ServicioApplication.java`: busca las tablas en todos los contextos
  - `bootstrap/src/main/resources/application.properties`: base de datos, archivo de avisos y Swagger UI
  - Contrato: ninguno — conecta los objetos
  - Cubre: AC1, AC4, AC6, AC7

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| Módulos `suscripciones/entities`, `usecases`, `adapters` y `frameworks`, y la raíz `pom.xml` | no | crear en la primera tarea que los necesita |
| `bootstrap/pom.xml` | sí | sumar `adapters` y `frameworks` |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** Spring Web MVC, Spring Data JPA, Flyway, H2 y springdoc 3.3.1, solo en `frameworks`
