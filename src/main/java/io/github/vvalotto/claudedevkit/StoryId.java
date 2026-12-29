package io.github.vvalotto.claudedevkit;

import java.util.regex.Pattern;

/** Reglas del ID de una historia, que se usa en nombres de archivo. */
public final class StoryId {

    private static final Pattern VALID = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]*");

    private StoryId() {}

    /**
     * Comprueba que el ID sirva como parte de un nombre de archivo.
     *
     * @param id ID recibido
     * @return el mismo ID
     */
    public static String require(String id) {
        if (!VALID.matcher(id).matches()) {
            throw new KitException(
                    "El ID «" + id + "» no es válido: usá letras, números, punto, guion y _.");
        }
        return id;
    }
}
