package servicio.suscripciones.frameworks.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import servicio.suscripciones.adapters.controllers.SuscripcionController;
import servicio.suscripciones.adapters.controllers.SuscripcionController.Ficha;
import servicio.suscripciones.adapters.controllers.SuscripcionController.Resultado;

/** Rutas de {@code /api/suscripciones}. */
@RestController
@RequestMapping(SuscripcionRouter.RUTA)
@Tag(name = "Suscripciones")
class SuscripcionRouter {

    static final String RUTA = "/api/suscripciones";

    private final SuscripcionController controller;

    SuscripcionRouter(SuscripcionController controller) {
        this.controller = controller;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Da de alta una suscripción")
    ResponseEntity<Resultado> crear(@RequestBody AltaRequest pedido) {
        Resultado creada = controller.crear(pedido.email(), pedido.plan());
        return ResponseEntity.created(URI.create(RUTA + "/" + creada.suscripcion().id()))
                .body(creada);
    }

    @PostMapping("/{id}/cancelacion")
    @Operation(summary = "Cancela una suscripción")
    Resultado cancelar(@PathVariable long id) {
        return controller.cancelar(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Muestra una suscripción")
    Ficha ver(@PathVariable long id) {
        return controller.ver(id);
    }
}
