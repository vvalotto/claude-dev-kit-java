package servicio.suscripciones.frameworks.web;

import io.swagger.v3.oas.annotations.media.Schema;

/** Datos para dar de alta una suscripción. */
record AltaRequest(
        @Schema(example = "ana@mail.com") String email,
        @Schema(example = "basico", allowableValues = {"basico", "premium"}) String plan) {}
