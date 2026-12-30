package agenda.contactos.data;

import agenda.contactos.domain.Contacto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Una fila de la tabla {@code contactos}. */
@Entity
@Table(name = "contactos")
class ContactoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String email;
    private String telefono;

    /** Lo usa JPA para crear el objeto antes de cargarle los datos de la fila. */
    protected ContactoEntity() {}

    ContactoEntity(Contacto contacto) {
        id = contacto.id();
        nombre = contacto.nombre();
        email = contacto.email();
        telefono = contacto.telefono();
    }

    Contacto aContacto() {
        return new Contacto(id, nombre, email, telefono);
    }
}
