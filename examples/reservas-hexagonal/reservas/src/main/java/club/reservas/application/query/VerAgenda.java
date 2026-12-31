package club.reservas.application.query;

import java.time.LocalDate;

/**
 * Consulta de los horarios ocupados.
 *
 * @param recurso qué se quiere reservar
 * @param fecha el día
 */
public record VerAgenda(String recurso, LocalDate fecha) {}
