package agenda.contactos.data;

import agenda.contactos.domain.Contacto;
import agenda.contactos.domain.Contactos;
import agenda.contactos.domain.EmailRepetido;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

/** Guarda los contactos en la base de datos. */
@Repository
class ContactosJpa implements Contactos {

    private final ContactoJpaRepository filas;

    ContactosJpa(ContactoJpaRepository filas) {
        this.filas = filas;
    }

    @Override
    public List<Contacto> todos() {
        return filas.findAll().stream().map(ContactoEntity::aContacto).toList();
    }

    @Override
    public Optional<Contacto> buscar(long id) {
        return filas.findById(id).map(ContactoEntity::aContacto);
    }

    @Override
    public Contacto guardar(Contacto contacto) {
        try {
            return filas.saveAndFlush(new ContactoEntity(contacto)).aContacto();
        } catch (DataIntegrityViolationException error) {
            // La única restricción que un Contacto válido puede violar es la del email.
            throw new EmailRepetido(contacto.email());
        }
    }

    @Override
    public void borrar(long id) {
        filas.deleteById(id);
    }
}
