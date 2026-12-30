# Diseño de tests: US-001

## T1 — Contacto

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| todos | válidos | "Ana Paz", "ana@mail.com", "2" | mismos datos | `conservaLosDatos` |
| todos | espacios y mayúsculas | " Ana ", " ANA@Mail.com ", " 2 " | "Ana", "ana@mail.com", "2" | `ordenaLosDatos` |
| nombre | nulo, vacío, espacios | null, "", "  " | `DatoInvalido` nombre | `rechazaUnNombreVacio` |
| teléfono | nulo, vacío, espacios | null, "", "  " | `DatoInvalido` teléfono | `rechazaUnTelefonoVacio` |
| email | nulo o sin la forma pedida | null, "", "ana", "@mail.com", "ana@", "a@b@c", "a na@mail.com" | `DatoInvalido` email | `rechazaUnEmailMalEscrito` |
| email | límite: lo mínimo válido | "a@b" | se acepta | `aceptaElEmailMasCorto` |

## T4 — ContactoService

| Entrada | Clase o valor límite | Caso | Esperado | Test |
|---|---|---|---|---|
| agenda | vacía | sin contactos | lista vacía | `sinContactosLaListaEstaVacia` |
| agenda | mayúsculas y acentos | "Zoe", "álvaro", "Bea" | álvaro, Bea, Zoe | `ordenaPorNombre` |
| id | existe / no existe | 1 / 9 | contacto / `ContactoInexistente` con 9 | `muestraUno`, `verUnoInexistenteFalla` |
| contacto | sin id | nuevo | queda guardado, con id | `creaUnContacto` |
| contacto | con id que existe | otros datos, id 1 | reemplazado, sin agregar otro | `reemplazaUnContacto` |
| contacto | con id que no existe | id 9 | `ContactoInexistente`, no se guarda | `reemplazarUnoInexistenteNoGuarda` |
| id a borrar | existe / no existe | 1 / 9 | se borra / `ContactoInexistente` | `borraUnContacto`, `borrarUnoInexistenteFalla` |

## T5 — Tabla de contactos

Se prueba en la Fase 5: necesita la base de datos.

## T6 — ContactosJpa

Se prueba en la Fase 5: necesita la base de datos.

## T7 — ContactoController

Se prueba en la Fase 5: necesita el servidor web.

## T8 — ContactoErrors

Se prueba en la Fase 5: necesita el servidor web.

## Integración

La base de los tests es H2 en memoria, con las tablas que crea la migración.

| Arista | Camino feliz: qué se verifica | Falla del contrato | Bordes sustituidos | AC |
|---|---|---|---|---|
| `src/main/java/agenda/contactos/data/ContactosJpa.java` → `src/main/java/agenda/contactos/data/ContactoEntity.java`, `src/main/java/agenda/contactos/data/ContactoJpaRepository.java`, `src/main/java/agenda/contactos/domain/Contacto.java`, `src/main/java/agenda/contactos/domain/Contactos.java` | guardar asigna un id; se lee lo guardado; reemplazar no agrega otro; borrar quita | un id que no existe: vacío al buscar y sin efecto al borrar, en `ContactosJpaIT` | archivo de la base | AC1, AC2, AC3, AC4 |
| `src/main/java/agenda/contactos/data/ContactosJpa.java` → `src/main/java/agenda/contactos/domain/EmailRepetido.java` | n/a — excepción | email repetido al crear y al reemplazar, en `ContactosJpaIT` | archivo de la base | AC7 |
| `src/main/java/agenda/contactos/web/ContactoController.java` → `src/main/java/agenda/contactos/domain/ContactoService.java`, `src/main/java/agenda/contactos/domain/Contacto.java`, `src/main/java/agenda/contactos/web/ContactoRequest.java`, `src/main/java/agenda/contactos/web/ContactoResponse.java` | código, cuerpo y encabezado `Location` de cada operación, en `ContactoControllerIT` | cuerpo que no es JSON e id que no es un número: 400 | archivo de la base, red | AC1, AC2, AC3, AC4 |
| `src/main/java/agenda/contactos/web/ContactoErrors.java` → `src/main/java/agenda/contactos/domain/ContactoInexistente.java`, `src/main/java/agenda/contactos/domain/DatoInvalido.java`, `src/main/java/agenda/contactos/domain/EmailRepetido.java` | n/a — solo traduce errores | 404, 400 y 409 con su detalle, en `ContactoControllerIT` | archivo de la base, red | AC5, AC6, AC7 |
| `src/main/java/agenda/contactos/domain/ContactoService.java` → `src/main/java/agenda/contactos/domain/Contacto.java`, `src/main/java/agenda/contactos/domain/ContactoInexistente.java`, `src/main/java/agenda/contactos/domain/Contactos.java` | n/a — `ContactoServiceTest` ya usa `Contacto` real; `Contactos` es una interfaz | n/a | — | — |
| `src/main/java/agenda/contactos/domain/Contacto.java` → `src/main/java/agenda/contactos/domain/DatoInvalido.java` | n/a — `ContactoTest` ya usa `DatoInvalido` real | n/a | — | — |
| `src/main/java/agenda/contactos/domain/Contactos.java` → `src/main/java/agenda/contactos/domain/Contacto.java` | n/a — interfaz | n/a | — | — |
| `src/main/java/agenda/contactos/data/ContactoEntity.java` → `src/main/java/agenda/contactos/domain/Contacto.java` | n/a — datos; lo cubre `ContactosJpaIT` | n/a | — | — |
| `src/main/java/agenda/contactos/data/ContactoJpaRepository.java` → `src/main/java/agenda/contactos/data/ContactoEntity.java` | n/a — interfaz; la cubre `ContactosJpaIT` | n/a | — | — |
| `src/main/java/agenda/contactos/web/ContactoRequest.java` → `src/main/java/agenda/contactos/domain/Contacto.java` | n/a — datos; lo cubre `ContactoControllerIT` | n/a | — | — |
| `src/main/java/agenda/contactos/web/ContactoResponse.java` → `src/main/java/agenda/contactos/domain/Contacto.java` | n/a — datos; lo cubre `ContactoControllerIT` | n/a | — | — |
