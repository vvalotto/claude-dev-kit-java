# Reporte de Implementación: US-001 - Administrar contactos

| Campo | Valor |
|-------|-------|
| **Historia de usuario** | US-001 |
| **Título** | Administrar contactos |
| **Perfil** | spring-rest |
| **Prioridad** | alta |
| **Puntos** | 5 |
| **Fecha del reporte** | 2026-12-30 |
| **Tiempo efectivo** | 6m 47s |

## Resumen ejecutivo

Una aplicación puede crear, ver, reemplazar y borrar contactos por HTTP, y una persona puede probarlo desde el navegador con Swagger UI. Los contactos se conservan al reiniciar.

Terminó aprobada, sin excepciones de calidad. Las fases las siguió Claude, sin una persona que aprobara.

## Componentes implementados

- ✅ **T1 — Contacto (model)**: `src/main/java/agenda/contactos/domain/Contacto.java`, `src/main/java/agenda/contactos/domain/DatoInvalido.java` (cubre AC1, AC6, AC7)
- ✅ **T2 — Errores del dominio (exception)**: `src/main/java/agenda/contactos/domain/ContactoInexistente.java`, `src/main/java/agenda/contactos/domain/EmailRepetido.java` (cubre AC5, AC7)
- ✅ **T3 — Contactos (repository_port)**: `src/main/java/agenda/contactos/domain/Contactos.java` (cubre AC1, AC2)
- ✅ **T4 — ContactoService (service)**: `src/main/java/agenda/contactos/domain/ContactoService.java` (cubre AC1, AC2, AC3, AC4, AC5)
- ✅ **T5 — Tabla de contactos (migration)**: `src/main/resources/db/migration/V1__crear_contactos.sql`, `src/main/java/agenda/contactos/data/ContactoEntity.java`, `src/main/java/agenda/contactos/data/ContactoJpaRepository.java` (cubre AC1, AC2, AC7)
- ✅ **T6 — ContactosJpa (repository)**: `src/main/java/agenda/contactos/data/ContactosJpa.java` (cubre AC1, AC2, AC3, AC4, AC7)
- ✅ **T7 — ContactoController (controller)**: `src/main/java/agenda/contactos/web/ContactoController.java`, `src/main/java/agenda/contactos/web/ContactoRequest.java`, `src/main/java/agenda/contactos/web/ContactoResponse.java` (cubre AC1, AC2, AC3, AC4, AC8)
- ✅ **T8 — ContactoErrors (error_handler)**: `src/main/java/agenda/contactos/web/ContactoErrors.java` (cubre AC5, AC6, AC7)
- ✅ **T9 — Configuración (application)**: `src/main/resources/application.properties` (cubre AC8)

## Criterios de aceptación

| Criterio | Escenario | Resultado |
| --- | --- | --- |
| AC1 | crea un contacto | ✅ pasa |
| AC2 | muestra todos, ordenados por nombre | ✅ pasa |
| AC2 | muestra uno | ✅ pasa |
| AC3 | reemplaza los datos | ✅ pasa |
| AC4 | borra un contacto | ✅ pasa |
| AC5 | informa que el id no existe | ✅ pasa |
| AC6 | rechaza un dato inválido y no guarda | ✅ pasa |
| AC7 | rechaza un email repetido al crear | ✅ pasa |
| AC7 | rechaza un email repetido al reemplazar | ✅ pasa |
| AC8 | ofrece una página para probar la API | ✅ pasa |

## Tests

| Tipo | Cantidad |
| --- | --- |
| Unitarios | 30 |
| Integración | 18 |
| Escenarios BDD | 10 |

## Calidad de código

**Estado:** APROBADO con CodeGuard

| Métrica | Valor | Umbral |
| --- | --- | --- |
| Complejidad ciclomática (máxima por método) | 3 | ≤ 10 |
| Cobertura (líneas y ramas) | 100.0% | ≥ 90.0% |

CodeGuard: 0 error(es) y 1 advertencia(s).

## Deuda técnica

- `EmailRepetido` no guarda el error de la base como causa. CodeGuard lo advierte.
- Swagger UI muestra los códigos 400, 404 y 409 en todas las operaciones, aunque algunas no los usen.
- Un cuerpo que no es JSON recibe el mensaje de Spring, en inglés.
- Si dos personas reemplazan el mismo contacto a la vez, queda el último cambio, sin aviso.

## Próximos pasos

- Buscar contactos por nombre.
- Pedir usuario y contraseña, antes de usarla desde otra computadora.

## Lecciones aprendidas

- Al planificar, el orden por nombre estaba en la consulta a la base, que deja a «Álvaro» después de «Zoe». Se cambió en el plan: lo resuelve el servicio.
- La restricción de la base resolvió los pedidos simultáneos: de seis altas con el mismo email, entró una.
- El escenario de Swagger falló la primera vez: la dirección corta redirige a la página, y el cliente de los tests no sigue redirecciones.

## Tiempo por fase

| Fase | Nombre | Duración |
| --- | --- | --- |
| 0 | Validación de Contexto | 0s |
| 1 | Generación de Escenarios BDD | 0s |
| 2 | Generación del Plan | 0s |
| 3 | Implementación Guiada por Tareas | 1m 51s |
| 4 | Tests Unitarios | 1m 19s |
| 5 | Tests de Integración | 54s |
| 6 | Validación BDD | 44s |
| 7 | Quality Gates | 28s |
| 8 | Documentación | 9s |
| 9 | Reporte Final | en curso |

El tiempo efectivo no cuenta las pausas y llega hasta que se generó este reporte. El tiempo final está en `/track-report`.

---

*Generado con el skill /implement-us. Datos tomados de `docs/plans/US-001-plan.md`, los resultados de Cucumber, `quality/reports/US-001-quality.json` y el tracking.*
