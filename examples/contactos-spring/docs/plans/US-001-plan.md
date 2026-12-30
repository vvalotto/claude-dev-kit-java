# Plan de Implementación: US-001 - Administrar contactos

## Información de la Historia

**US:** US-001
**Título:** Administrar contactos
**Prioridad:** alta
**Puntos:** 5
**Perfil:** spring-rest
**Patrón:** layered

## Resumen

**Como** desarrollador de una aplicación de agenda
**Quiero** una API para administrar contactos
**Para** guardarlos y consultarlos desde cualquier pantalla

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | Crea un contacto | T1, T3, T4, T5, T6, T7 |
| AC2 | Muestra todos o uno | T3, T4, T5, T6, T7 |
| AC3 | Reemplaza los datos | T4, T6, T7 |
| AC4 | Borra | T4, T6, T7 |
| AC5 | Id inexistente: 404 | T2, T4, T8 |
| AC6 | Dato inválido: 400 | T1, T8 |
| AC7 | Email repetido: 409 | T1, T2, T5, T6, T8 |
| AC8 | Swagger UI | T7, T9 |

## Tareas

- [x] T1 — Contacto (model)
  - `src/main/java/agenda/contactos/domain/Contacto.java`: datos de un contacto, validados
  - `src/main/java/agenda/contactos/domain/DatoInvalido.java`: error con el nombre del dato
  - Contrato:
    - `Contacto(Long id, String nombre, String email, String telefono)` — quita los espacios de los extremos y pasa el email a minúsculas; `id` es nulo si todavía no se guardó; lanza `DatoInvalido` si el nombre o el teléfono es nulo o vacío, o si el email no tiene la forma `usuario@dominio`, sin espacios y con una sola arroba
    - `DatoInvalido(String dato, String motivo)`
  - Cubre: AC1, AC6, AC7
- [x] T2 — Errores del dominio (exception)
  - `src/main/java/agenda/contactos/domain/ContactoInexistente.java`: no hay un contacto con ese id
  - `src/main/java/agenda/contactos/domain/EmailRepetido.java`: otro contacto tiene ese email
  - Contrato:
    - `ContactoInexistente(long id)`
    - `EmailRepetido(String email)`
  - Cubre: AC5, AC7
- [x] T3 — Contactos (repository_port)
  - `src/main/java/agenda/contactos/domain/Contactos.java`: dónde se guardan
  - Contrato:
    - `List<Contacto> Contactos.todos()` — en cualquier orden
    - `Optional<Contacto> Contactos.buscar(long id)`
    - `Contacto Contactos.guardar(Contacto contacto)` — devuelve el contacto con su id; lanza `EmailRepetido`
    - `void Contactos.borrar(long id)` — sin efecto si no existe
  - Cubre: AC1, AC2
- [x] T4 — ContactoService (service)
  - `src/main/java/agenda/contactos/domain/ContactoService.java`: operaciones de la agenda
  - Contrato:
    - `ContactoService(Contactos contactos)`
    - `List<Contacto> ContactoService.todos()` — por nombre, sin distinguir mayúsculas ni acentos
    - `Contacto ContactoService.ver(long id)` — lanza `ContactoInexistente`
    - `Contacto ContactoService.guardar(Contacto contacto)` — crea si no tiene id y, si lo tiene, reemplaza; lanza `ContactoInexistente` y `EmailRepetido`
    - `void ContactoService.borrar(long id)` — lanza `ContactoInexistente`
  - Cubre: AC1, AC2, AC3, AC4, AC5
- [x] T5 — Tabla de contactos (migration)
  - `src/main/resources/db/migration/V1__crear_contactos.sql`: tabla con el email único
  - `src/main/java/agenda/contactos/data/ContactoEntity.java`: una fila
  - `src/main/java/agenda/contactos/data/ContactoJpaRepository.java`: interfaz de Spring Data
  - Contrato: ninguno — tabla y clases internas de `data`
  - Cubre: AC1, AC2, AC7
- [x] T6 — ContactosJpa (repository)
  - `src/main/java/agenda/contactos/data/ContactosJpa.java`: implementa `Contactos`
  - Contrato:
    - `ContactosJpa(ContactoJpaRepository filas)`
    - `Contacto ContactosJpa.guardar(Contacto contacto)` — convierte la violación de una restricción (la única que un contacto válido puede violar es la del email) en `EmailRepetido`
  - Cubre: AC1, AC2, AC3, AC4, AC7
- [x] T7 — ContactoController (controller)
  - `src/main/java/agenda/contactos/web/ContactoController.java`: rutas de `/api/contactos`
  - `src/main/java/agenda/contactos/web/ContactoRequest.java`: cuerpo de un pedido
  - `src/main/java/agenda/contactos/web/ContactoResponse.java`: cuerpo de una respuesta
  - Contrato:
    - `ContactoController(ContactoService servicio)`
    - `List<ContactoResponse> ContactoController.todos()` — GET, 200
    - `ContactoResponse ContactoController.ver(long id)` — GET con id, 200
    - `ResponseEntity<ContactoResponse> ContactoController.crear(ContactoRequest pedido)` — POST, 201 con `Location`
    - `ContactoResponse ContactoController.reemplazar(long id, ContactoRequest pedido)` — PUT, 200
    - `void ContactoController.borrar(long id)` — DELETE, 204
  - Cubre: AC1, AC2, AC3, AC4, AC8
- [x] T8 — ContactoErrors (error_handler)
  - `src/main/java/agenda/contactos/web/ContactoErrors.java`: errores del dominio a códigos HTTP
  - Contrato:
    - `ProblemDetail ContactoErrors.inexistente(ContactoInexistente error)` — 404
    - `ProblemDetail ContactoErrors.invalido(DatoInvalido error)` — 400
    - `ProblemDetail ContactoErrors.repetido(EmailRepetido error)` — 409
  - Cubre: AC5, AC6, AC7
- [x] T9 — Configuración (application)
  - `src/main/resources/application.properties`: base de datos, errores y Swagger
  - Contrato: ninguno — solo configuración
  - Cubre: AC8

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `AgendaApplication` (`src/main/java/agenda/AgendaApplication.java`) | sí | reutilizar, sin cambios |
| `application.properties` (`src/main/resources/application.properties`) | sí | modificar |

**Historias bloqueantes:** ninguna
**Librerías nuevas:** ninguna; las trae la plantilla del `pom.xml`
