package servicio.suscripciones.frameworks.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import servicio.suscripciones.entities.Email;
import servicio.suscripciones.entities.Plan;
import servicio.suscripciones.entities.Suscripcion;

/** Una fila de la tabla {@code suscripciones}. */
@Entity
@Table(name = "suscripciones")
class SuscripcionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    /** El email mientras está activa; nulo después. La tabla no admite repetidos. */
    private String emailActivo;

    @Enumerated(EnumType.STRING)
    private Plan plan;

    private LocalDate alta;
    private LocalDate baja;

    /** Lo usa JPA para crear el objeto antes de cargarle los datos de la fila. */
    protected SuscripcionModel() {}

    /** Una fila nueva, de una suscripción activa. */
    SuscripcionModel(Suscripcion nueva) {
        email = nueva.email().direccion();
        emailActivo = email;
        plan = nueva.plan();
        alta = nueva.alta();
    }

    Suscripcion aSuscripcion() {
        return new Suscripcion(id, new Email(email), plan, alta, baja);
    }
}
