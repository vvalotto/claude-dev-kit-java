package io.github.vvalotto.claudedevkit.check;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Lo que encontró una verificación. Los errores la hacen fallar; los avisos no. */
final class Findings {

    private final List<String> errors = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();

    void error(String message) {
        errors.add(message);
    }

    void warn(String message) {
        warnings.add(message);
    }

    void addAll(Collection<String> messages) {
        errors.addAll(messages);
    }

    List<String> errors() {
        return List.copyOf(errors);
    }

    List<String> warnings() {
        return List.copyOf(warnings);
    }

    /**
     * Muestra el resultado y devuelve el código de salida.
     *
     * @param subject archivo o cosa verificada
     * @param success qué se comprobó, si no hubo errores
     */
    int print(PrintWriter out, String subject, String success) {
        errors.forEach(error -> out.println("❌ " + error));
        warnings.forEach(warning -> out.println("⚠️  " + warning));
        if (errors.isEmpty()) {
            out.println("✅ " + subject + " — " + success);
            return 0;
        }
        out.println();
        out.println(errors.size() + " problema(s) en " + subject + ".");
        return 1;
    }
}
