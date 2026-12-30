package club.reservas.domain.agenda;

/**
 * Una reserva ya aceptada en una agenda.
 *
 * @param numero lo que recibe el usuario para consultarla
 * @param horario cuándo se usa el recurso
 * @param nombre quién reservó
 */
public record Reserva(String numero, Horario horario, String nombre) {

    /**
     * Valida que se sepa quién reservó.
     *
     * @throws ReservaRechazada si el nombre está vacío
     */
    public Reserva {
        if (nombre.isBlank()) {
            throw new ReservaRechazada("Falta el nombre de quien reserva");
        }
    }
}
