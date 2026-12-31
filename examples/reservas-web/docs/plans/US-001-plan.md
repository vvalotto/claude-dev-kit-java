# Plan de Implementación: US-001 - Reservar desde el navegador

## Información de la Historia

**US:** US-001
**Título:** Reservar desde el navegador
**Prioridad:** alta
**Puntos:** 5
**Perfil:** spring-webapp
**Patrón:** layered

## Resumen

**Como** socio del club
**Quiero** ver los horarios y reservar una cancha desde el navegador
**Para** no tener que llamar por teléfono ni usar la terminal

## Trazabilidad

| Criterio | Descripción | Tareas |
|---|---|---|
| AC1 | Horas libres, ocupadas y pasadas | T2, T5, T6 |
| AC2 | Reserva una hora libre | T1, T3, T5, T6 |
| AC3 | Motivo del rechazo y datos conservados | T3, T5, T6 |
| AC4 | Consulta por número | T1, T5, T6 |
| AC5 | Fecha o cancha inválida | T2, T5, T6 |
| AC6 | El HTML se ve como texto | T5 |
| AC7 | Teclado y teléfono | T4, T5 |

## Tareas

- [x] T1 — Conexión con el negocio (config)
  - `src/main/java/sitio/config/ReservasConfig.java`: crea la entrada al módulo de reservas y el reloj
  - `src/main/java/sitio/config/SeguridadConfig.java`: páginas sin usuario, con protección CSRF y política de contenido
  - Contrato: ninguno — solo conecta piezas que ya existen
  - Cubre: AC2, AC4
- [x] T2 — Oferta (settings)
  - `src/main/java/sitio/reservas/web/Oferta.java`: canchas y horas de apertura configuradas
  - `src/main/java/sitio/reservas/web/Franja.java`: una hora del día y si se puede reservar
  - Contrato:
    - `Oferta(List<String> canchas, int abre, int cierra)` — lanza `IllegalArgumentException` si no hay canchas o si no se cumple 0 ≤ abre < cierra ≤ 23
    - `boolean Oferta.tiene(String cancha)`
    - `List<Franja> Oferta.franjas(LocalDate dia, List<ReservasApi.Turno> ocupados, LocalDateTime ahora)` — una por hora; pasada si empezó antes de `ahora`, ocupada si comparte algún momento con un turno, y si no, libre
    - `Franja(LocalTime desde, LocalTime hasta, Franja.Estado estado)`
    - `boolean Franja.libre()`
  - Cubre: AC1, AC5
- [x] T3 — ReservaForm (form)
  - `src/main/java/sitio/reservas/web/ReservaForm.java`: lo que se escribió en el formulario
  - Contrato:
    - `ReservaForm(String recurso, String fecha, String desde, String hasta, String nombre)` — un dato que no llegó queda vacío
  - Cubre: AC2, AC3
- [x] T4 — Diseño común (layout)
  - `src/main/resources/templates/layout.html`: encabezado y menú
  - `src/main/resources/static/css/estilos.css`: estilos, también para pantallas angostas
  - `src/main/resources/templates/error/404.html`: dirección que no existe
  - `src/main/resources/templates/error/4xx.html`: pedido que no se puede atender, por ejemplo un formulario vencido
  - `src/main/resources/templates/error/5xx.html`: error inesperado
  - Contrato: ninguno — solo presentación
  - Cubre: AC7
- [x] T5 — Páginas (template)
  - `src/main/resources/templates/reservas/inicio.html`: horarios de una cancha en un día
  - `src/main/resources/templates/reservas/nueva.html`: formulario para reservar
  - `src/main/resources/templates/reservas/reserva.html`: una reserva y su número
  - `src/main/resources/templates/reservas/consulta.html`: búsqueda por número
  - Contrato: ninguno — solo presentación
  - Cubre: AC1, AC2, AC3, AC4, AC5, AC6, AC7
- [x] T6 — ReservasController (controller)
  - `src/main/java/sitio/reservas/web/ReservasController.java`: rutas del sitio
  - Contrato:
    - `ReservasController(ReservasApi reservas, Oferta oferta, Clock reloj)`
    - `ModelAndView ReservasController.inicio(String recurso, String fecha)` — GET `/`, 200; 400 si un dato es inválido
    - `ModelAndView ReservasController.nueva(ReservaForm form)` — GET `/reservas/nueva`, 200
    - `ModelAndView ReservasController.reservar(ReservaForm form, RedirectAttributes redireccion)` — POST `/reservas`, redirección a la reserva; 422 si se rechaza
    - `ModelAndView ReservasController.consulta(String numero)` — GET `/reservas`, el formulario; con número, lo mismo que `ver`
    - `ModelAndView ReservasController.ver(String numero)` — GET `/reservas/{numero}`, 200; 404 si no existe
  - Cubre: AC1, AC2, AC3, AC4, AC5
- [x] T7 — Configuración (application)
  - `src/main/java/sitio/SitioApplication.java`: carga la configuración del club
  - `src/main/resources/application.properties`: canchas, horario y dónde se guardan las reservas
  - Contrato: ninguno — solo configuración
  - Cubre: AC1, AC5

## Dependencias e integración

| Elemento | ¿Existe? | Acción |
|---|---|---|
| `ReservasApi` (`club.reservas.api`, del módulo `ar.edu.ejemplo:reservas`) | sí | reutilizar, sin cambios |
| `SitioApplication` (`src/main/java/sitio/SitioApplication.java`) | sí | modificar |

**Historias bloqueantes:** US-003 de `../reservas-hexagonal`, ya terminada: horarios ocupados de un día
**Librerías nuevas:** ninguna; las trae la plantilla del `pom.xml`
