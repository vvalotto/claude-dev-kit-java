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

    /**
     * Dice si la reserva es la de ese número.
     *
     * @param otro el buscado, sin distinguir mayúsculas
     * @return falso si es de otra
     */
    public boolean tieneNumero(String otro) {
        return numero.equalsIgnoreCase(otro);
    }
}
