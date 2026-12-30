package agenda.contactos.domain;

import java.util.List;
import java.util.Optional;

/** Dónde se guardan los contactos. */
public interface Contactos {

    /** Todos los contactos, en cualquier orden. */
    List<Contacto> todos();

    /** El contacto con ese id, si existe. */
    Optional<Contacto> buscar(long id);

    /**
     * Agrega el contacto si no tiene id y, si lo tiene, reemplaza al que estaba.
     *
     * @return el contacto guardado, con su id
     * @throws EmailRepetido si otro contacto tiene el mismo email
     */
    Contacto guardar(Contacto contacto);

    /** Borra el contacto con ese id. Si no existe, no hace nada. */
    void borrar(long id);
}
