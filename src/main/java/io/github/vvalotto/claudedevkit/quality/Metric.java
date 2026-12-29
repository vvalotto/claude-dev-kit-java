package io.github.vvalotto.claudedevkit.quality;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

/** Lo que mide el control de calidad. Una excepción aceptada cubre una sola. */
enum Metric {
    /** Seguridad y errores que informa CodeGuard. */
    CODEGUARD,
    /** Complejidad ciclomática. */
    CC,
    /** Líneas y ramas que ejecutan los tests. */
    COBERTURA;

    /** El nombre que se escribe en la línea de comandos y en el informe. */
    @JsonValue
    @Override
    public String toString() {
        return name().toLowerCase(Locale.ROOT);
    }
}
