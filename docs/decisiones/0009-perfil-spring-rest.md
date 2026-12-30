# 0009. El perfil de API web usa Spring y separa el dominio

- **Fecha:** 2026-12-30
- **Estado:** Propuesta

## Contexto

El kit base tiene `flask-rest`, un perfil para APIs con un dominio que no conoce el framework. En Java, lo más usado para ese trabajo es Spring Boot, que resuelve la web, la base de datos y la conexión entre clases.

## Decisión

- **Un solo módulo, con un paquete por funcionalidad:** `{feature}.web` y `{feature}.data` usan `{feature}.domain`, y nunca al revés. Para varios contextos con reglas complejas está `hexagonal-ddd-bc`.
- **El dominio no usa Spring, salvo `@Service` y `@Transactional`.** Son marcas: el servicio se crea y se prueba sin arrancar Spring. Sin ellas habría que declarar a mano cada servicio y sus transacciones.
- **Las capas las controla `ArquitecturaTest`,** con ArchUnit, como en el perfil hexagonal.
- **La API trae Swagger UI,** una página para ver y probar las operaciones.
- **La base del ejemplo es H2, en un archivo.** No hay que instalar nada, ni Docker. Las tablas las crea Flyway con archivos SQL numerados.

## Consecuencias

- Los datos se convierten dos veces: de la base al modelo y del modelo a la respuesta. A cambio, modificar una tabla no cambia la API.
- H2 alcanza para una computadora. Con PostgreSQL cambian la dirección de la base y la dependencia, y los tests deben usar PostgreSQL, como en `reservas-hexagonal`.
- El perfil no incluye usuarios ni contraseñas. Mientras tanto, el ejemplo solo responde a la propia computadora.
