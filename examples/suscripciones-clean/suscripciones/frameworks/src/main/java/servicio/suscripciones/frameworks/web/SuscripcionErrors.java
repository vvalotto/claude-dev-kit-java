package servicio.suscripciones.frameworks.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import servicio.suscripciones.entities.DatoInvalido;
import servicio.suscripciones.entities.SuscripcionYaCancelada;
import servicio.suscripciones.usecases.SuscripcionInexistente;
import servicio.suscripciones.usecases.ports.EmailConSuscripcion;

/** Traduce los errores de las suscripciones a códigos HTTP. */
@RestControllerAdvice(assignableTypes = SuscripcionRouter.class)
class SuscripcionErrors {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ProblemDetail invalido(DatoInvalido error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ProblemDetail inexistente(SuscripcionInexistente error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
    }

    @ExceptionHandler({EmailConSuscripcion.class, SuscripcionYaCancelada.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    ProblemDetail conflicto(RuntimeException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
    }
}
