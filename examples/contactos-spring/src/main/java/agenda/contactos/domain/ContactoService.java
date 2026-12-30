package agenda.contactos.domain;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Operaciones de la agenda. */
@Service
public class ContactoService {

    private final Contactos contactos;

    /** Recibe el lugar donde se guardan los contactos. */
    public ContactoService(Contactos contactos) {
        this.contactos = contactos;
    }

    /** Todos los contactos por nombre, sin distinguir mayúsculas ni acentos. */
    @Transactional(readOnly = true)
    public List<Contacto> todos() {
        Collator alfabeto = Collator.getInstance(Locale.of("es"));
        alfabeto.setStrength(Collator.PRIMARY);
        return contactos.todos().stream()
                .sorted(Comparator.comparing(Contacto::nombre, alfabeto))
                .toList();
    }

    /**
     * Un contacto.
     *
     * @throws ContactoInexistente si no hay uno con ese id
     */
    @Transactional(readOnly = true)
    public Contacto ver(long id) {
        return contactos.buscar(id).orElseThrow(() -> new ContactoInexistente(id));
    }

    /**
     * Crea el contacto si no tiene id y, si lo tiene, reemplaza los datos del que estaba.
     *
     * @return el contacto guardado, con su id
     * @throws ContactoInexistente si tiene id y no hay un contacto con ese id
     * @throws EmailRepetido si otro contacto tiene el mismo email
     */
    @Transactional
    public Contacto guardar(Contacto contacto) {
        if (contacto.id() != null) {
            ver(contacto.id());
        }
        return contactos.guardar(contacto);
    }

    /**
     * Borra un contacto.
     *
     * @throws ContactoInexistente si no hay uno con ese id
     */
    @Transactional
    public void borrar(long id) {
        ver(id);
        contactos.borrar(id);
    }
}
