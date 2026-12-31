# Diseño de tests: US-001

## T1 — Plan

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| nombre | existe; con mayúsculas y espacios | "basico", "premium", " Premium " | el plan | `encuentraPorNombre` |
| nombre | no existe, vacío, nulo; parecido | "oro", "basic", "básico", "", nulo | `DatoInvalido` | `rechazaUnoQueNoExiste` |

## T2 — Email

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| dirección | válida; con mayúsculas y espacios alrededor | "ANA@Mail.com" | "ana@mail.com" | `normalizaLaDireccion` |
| dirección | nula, vacía, sin arroba, sin una de las partes, con dos arrobas, con un espacio en el medio | "ana", "@mail.com", "ana@@mail.com" | `DatoInvalido` | `rechazaLoQueNoEsUnaDireccion` |

## T3 — Suscripcion

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| datos | nueva | Ana, básico, lunes | sin número ni baja | `unaNuevaEstaActivaYSinNumero` |
| fecha | activa | martes | baja el martes | `alCancelarGuardaLaFecha` |
| fecha | ya cancelada | martes, con baja el lunes | `SuscripcionYaCancelada`; sigue el lunes | `noSeCancelaDosVeces` |

## T4 y T5 — Puertos

Son interfaces. `Suscripciones` se prueba en T9 y `Avisos`, en T10.

## T6 — DarDeAltaUseCase

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| pedido | válido | Ana, premium | número, fecha de hoy, avisado | `creaLaSuscripcionYAvisa` |
| pedido | con una activa | el mismo email en mayúsculas | `EmailConSuscripcion`, sin otro aviso | `siYaTieneUnaActivaNoAvisa` |
| pedido | dato inválido o nulo | "ana"; "oro"; nulos | `DatoInvalido`; no guarda ni avisa | `unDatoInvalidoNoGuardaNiAvisa` |
| aviso | falla | — | queda guardada, `avisado` en falso | `siFallaElAvisoLaSuscripcionQueda` |

## T7 — CancelarUseCase

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| número | activa | 1 | baja de hoy guardada, avisado | `guardaLaBajaYAvisa` |
| número | no existe | 2 | `SuscripcionInexistente`, sin aviso | `unaQueNoExisteSeRechaza` |
| número | ya cancelada | 1, dos veces | `SuscripcionYaCancelada`, un solo aviso | `unaYaCanceladaNoAvisaDeNuevo` |
| aviso | falla | — | la baja queda, `avisado` en falso | `siFallaElAvisoLaBajaQueda` |

## T8 — VerSuscripcionUseCase

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| número | activa y después cancelada | 1 | sus datos, sin baja y con baja | `muestraUnaActivaYDespuesCancelada` |
| número | no existe | 3 | `SuscripcionInexistente` | `unaQueNoExisteSeRechaza` |

## T9 — SuscripcionesJpa

Se prueba en la Fase 5: necesita la base de datos.

## T10 — Adaptadores

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| resultado del alta | — | avisado | ficha activa, avisado | `alCrearMuestraLaSuscripcionActiva` |
| resultado de la baja | — | sin avisar | ficha cancelada, sin avisar | `alCancelarMuestraLaBaja` |
| consulta | sin baja y con baja | — | `activa` y `cancelada` | `elEstadoSaleDeLaBaja` |

`AvisosEnArchivo` se prueba en la Fase 5: escribe un archivo.

## T11 — SuscripcionRouter

Se prueba en la Fase 5: necesita el servidor web.

## Integración

La base de los tests es H2, con las tablas que crea la migración. En `bootstrap` se usa el programa completo.

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `bootstrap/src/main/java/servicio/bootstrap/SuscripcionesConfig.java` → `suscripciones/adapters/src/main/java/servicio/suscripciones/adapters/controllers/SuscripcionController.java`, `suscripciones/adapters/src/main/java/servicio/suscripciones/adapters/gateways/AvisosEnArchivo.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/CancelarUseCase.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/DarDeAltaUseCase.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/VerSuscripcionUseCase.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Avisos.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Suscripciones.java` | un alta llega a la base y al archivo de avisos; Swagger UI muestra las tres operaciones, en `ServicioApplicationIT` | n/a — solo conecta; las fallas están en los escenarios | puerto libre, carpeta temporal | AC1, AC6 |
| `suscripciones/adapters/src/main/java/servicio/suscripciones/adapters/controllers/SuscripcionController.java` → `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/CancelarUseCase.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/DarDeAltaUseCase.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/VerSuscripcionUseCase.java` | n/a — sus tests reemplazan los casos de uso; `SuscripcionRouterIT` y los escenarios los usan reales | n/a | — | — |
| `suscripciones/adapters/src/main/java/servicio/suscripciones/adapters/gateways/AvisosEnArchivo.java` → `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/AvisoNoEnviado.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Avisos.java` | un renglón por aviso, creando la carpeta, en `AvisosEnArchivoIT` | no se puede escribir: `AvisoNoEnviado` con su causa | carpeta temporal | AC1, AC4, AC7 |
| `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionesJpa.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Email.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Suscripcion.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/SuscripcionYaCancelada.java`, `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionJpaRepository.java`, `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionModel.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/EmailConSuscripcion.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Suscripciones.java` | lee lo guardado; guarda la baja; acepta otra activa después de una baja, en `SuscripcionesJpaIT` | otra activa con el mismo email; baja que otro guardó antes; ocho a la vez: una sola | archivo de la base | AC1, AC2, AC4, AC5, AC6 |
| `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/web/SuscripcionErrors.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/DatoInvalido.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/SuscripcionInexistente.java` | n/a — solo traduce errores | 400, 404 y 409 con su detalle, en `SuscripcionRouterIT` | reloj, avisos, red | AC2, AC3, AC5 |
| `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/web/SuscripcionRouter.java` → `suscripciones/adapters/src/main/java/servicio/suscripciones/adapters/controllers/SuscripcionController.java`, `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/web/AltaRequest.java` | código, cuerpo y encabezado `Location`, en `SuscripcionRouterIT` | cuerpo o número ilegible: 400 | reloj, avisos, red | AC1, AC4, AC6 |
| `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Email.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/DatoInvalido.java` | n/a — `EmailTest` ya lo usa real | n/a | — | — |
| `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Plan.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/DatoInvalido.java` | n/a — `PlanTest` ya lo usa real | n/a | — | — |
| `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Suscripcion.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Email.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Plan.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/SuscripcionYaCancelada.java` | n/a — `SuscripcionTest` ya los usa reales | n/a | — | — |
| `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionJpaRepository.java` → `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionModel.java` | n/a — interfaz; la cubre `SuscripcionesJpaIT` | n/a | — | — |
| `suscripciones/frameworks/src/main/java/servicio/suscripciones/frameworks/persistence/SuscripcionModel.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Email.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Plan.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Suscripcion.java` | n/a — datos; lo cubre `SuscripcionesJpaIT` | n/a | — | — |
| `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/CancelarUseCase.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Email.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Plan.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Suscripcion.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/SuscripcionInexistente.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/AvisoNoEnviado.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Avisos.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Suscripciones.java` | n/a — `CancelarUseCaseTest` ya usa las entities reales; los puertos son interfaces | n/a | — | — |
| `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/DarDeAltaUseCase.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Email.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Plan.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Suscripcion.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/AvisoNoEnviado.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Avisos.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Suscripciones.java` | n/a — `DarDeAltaUseCaseTest` ya usa las entities reales; los puertos son interfaces | n/a | — | — |
| `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/VerSuscripcionUseCase.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Email.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Plan.java`, `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Suscripcion.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/SuscripcionInexistente.java`, `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Suscripciones.java` | n/a — `VerSuscripcionUseCaseTest` ya usa las entities reales | n/a | — | — |
| `suscripciones/usecases/src/main/java/servicio/suscripciones/usecases/ports/Suscripciones.java` → `suscripciones/entities/src/main/java/servicio/suscripciones/entities/Suscripcion.java` | n/a — interfaz | n/a | — | — |
