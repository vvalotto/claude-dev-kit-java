package club.reservas.application.query;

import java.time.LocalDate;

/**
 * Datos de una reserva, para mostrar.
 *
 * @param numero el de la reserva
 * @param recurso qué se reservó
 * @param fecha el día
 * @param horario desde y hasta, como «10:00 a 11:00»
 * @param nombre quién reservó
 */
public record VerReservaView(
        String numero, String recurso, LocalDate fecha, String horario, String nombre) {}
