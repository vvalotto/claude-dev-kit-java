package io.github.vvalotto.claudedevkit.install;

/**
 * Opción que se le ofrece al usuario.
 *
 * @param id nombre que se guarda
 * @param title nombre que se muestra
 * @param description para qué sirve
 */
record Choice(String id, String title, String description) {}
