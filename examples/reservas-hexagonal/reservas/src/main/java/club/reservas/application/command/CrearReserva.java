package club.reservas.application.command;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Pedido de una reserva.
 *
 * @param recurso qué se reserva
 * @param fecha el día
 * @param desde hora en que empieza
 * @param hasta hora en que termina
 * @param nombre quién reserva
 */
public record CrearReserva(
        String recurso, LocalDate fecha, LocalTime desde, LocalTime hasta, String nombre) {}
