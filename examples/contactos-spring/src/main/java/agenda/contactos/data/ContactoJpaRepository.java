package agenda.contactos.data;

import org.springframework.data.jpa.repository.JpaRepository;

/** Consultas a la tabla {@code contactos}. Spring Data genera la implementación. */
interface ContactoJpaRepository extends JpaRepository<ContactoEntity, Long> {}
