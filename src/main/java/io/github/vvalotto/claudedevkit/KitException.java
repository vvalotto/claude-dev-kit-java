package io.github.vvalotto.claudedevkit;

/** Problema que quien usa el kit puede corregir. El mensaje se muestra tal cual, sin traza. */
public final class KitException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param message qué pasó y cómo seguir
     */
    public KitException(String message) {
        super(message);
    }

    /**
     * Crea el error a partir de otro.
     *
     * @param message qué pasó y cómo seguir
     * @param cause error de origen
     */
    public KitException(String message, Throwable cause) {
        super(message, cause);
    }
}
