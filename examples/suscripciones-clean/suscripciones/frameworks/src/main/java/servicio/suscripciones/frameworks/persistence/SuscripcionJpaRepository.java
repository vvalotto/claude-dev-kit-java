package servicio.suscripciones.frameworks.persistence;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/** Consultas a la tabla {@code suscripciones}. Spring Data genera la implementación. */
interface SuscripcionJpaRepository extends JpaRepository<SuscripcionModel, Long> {

    /** Guarda la baja si todavía no tenía una. Devuelve cuántas filas cambió: una o ninguna. */
    @Modifying(clearAutomatically = true)
    @Query(
            """
            UPDATE SuscripcionModel s SET s.baja = :baja, s.emailActivo = NULL
            WHERE s.id = :id AND s.baja IS NULL""")
    int cancelar(long id, LocalDate baja);
}
