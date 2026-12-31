package servicio.suscripciones.entities;

import java.time.LocalDate;

/** El acceso de un email al servicio, con un plan. Está activa hasta que se cancela. */
public final class Suscripcion {

    private final Long id;
    private final Email email;
    private final Plan plan;
    private final LocalDate alta;
    private LocalDate baja;

    /**
     * Una suscripción ya guardada.
     *
     * @param id su número; nulo si todavía no se guardó
     * @param email a quién pertenece
     * @param plan lo que contrató
     * @param alta desde cuándo
     * @param baja hasta cuándo; nula si está activa
     */
    public Suscripcion(Long id, Email email, Plan plan, LocalDate alta, LocalDate baja) {
        this.id = id;
        this.email = email;
        this.plan = plan;
        this.alta = alta;
        this.baja = baja;
    }

    /** Una suscripción activa, todavía sin número. */
    public static Suscripcion nueva(Email email, Plan plan, LocalDate alta) {
        return new Suscripcion(null, email, plan, alta, null);
    }

    /**
     * La da de baja.
     *
     * @throws SuscripcionYaCancelada si ya tenía una baja, que no cambia
     */
    public void cancelar(LocalDate fecha) {
        if (baja != null) {
            throw new SuscripcionYaCancelada(id);
        }
        baja = fecha;
    }

    /** Su número; nulo si todavía no se guardó. */
    public Long id() {
        return id;
    }

    /** A quién pertenece. */
    public Email email() {
        return email;
    }

    /** Lo que contrató. */
    public Plan plan() {
        return plan;
    }

    /** Desde cuándo. */
    public LocalDate alta() {
        return alta;
    }

    /** Hasta cuándo; nula si está activa. */
    public LocalDate baja() {
        return baja;
    }
}
