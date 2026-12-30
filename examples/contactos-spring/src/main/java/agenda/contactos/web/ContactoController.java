package agenda.contactos.web;

import agenda.contactos.domain.Contacto;
import agenda.contactos.domain.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Rutas de {@code /api/contactos}. */
@RestController
@RequestMapping(ContactoController.RUTA)
@Tag(name = "Contactos")
class ContactoController {

    static final String RUTA = "/api/contactos";

    private final ContactoService servicio;

    ContactoController(ContactoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Muestra todos los contactos, ordenados por nombre")
    List<ContactoResponse> todos() {
        return servicio.todos().stream().map(ContactoResponse::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Muestra un contacto")
    ContactoResponse ver(@PathVariable long id) {
        return ContactoResponse.de(servicio.ver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un contacto")
    ResponseEntity<ContactoResponse> crear(@RequestBody ContactoRequest pedido) {
        Contacto creado = servicio.guardar(pedido.aContacto(null));
        return ResponseEntity.created(URI.create(RUTA + "/" + creado.id()))
                .body(ContactoResponse.de(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Reemplaza los datos de un contacto")
    ContactoResponse reemplazar(@PathVariable long id, @RequestBody ContactoRequest pedido) {
        return ContactoResponse.de(servicio.guardar(pedido.aContacto(id)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Borra un contacto")
    void borrar(@PathVariable long id) {
        servicio.borrar(id);
    }
}
