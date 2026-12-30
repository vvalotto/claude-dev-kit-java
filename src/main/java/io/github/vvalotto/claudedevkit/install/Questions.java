package io.github.vvalotto.claudedevkit.install;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/** Preguntas de opción múltiple en la terminal. */
final class Questions {

    private final BufferedReader in =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    private final PrintWriter out;

    Questions(PrintWriter out) {
        this.out = out;
    }

    /**
     * Resuelve una elección: la indicada en la línea de comandos, la única posible o la que
     * responda el usuario.
     *
     * @param question pregunta que se muestra
     * @param option opción de la línea de comandos que la contesta
     * @param given valor ya conocido, o nulo
     * @param choices opciones, con la sugerida primero
     */
    Choice choose(String question, String option, String given, List<Choice> choices)
            throws IOException {
        if (given != null) {
            return choices.stream()
                    .filter(choice -> choice.id().equals(given))
                    .findFirst()
                    .orElseThrow(() -> unknown(option, given, choices));
        }
        return choices.size() == 1 ? choices.getFirst() : ask(question, option, choices);
    }

    private Choice ask(String question, String option, List<Choice> choices) throws IOException {
        out.println(question);
        for (int index = 0; index < choices.size(); index++) {
            Choice choice = choices.get(index);
            out.println("  " + (index + 1) + ". " + choice.title() + " — " + choice.description());
        }
        while (true) {
            out.println("Elegí un número (Enter para 1):");
            out.flush();
            String answer = in.readLine();
            if (answer == null) {
                throw new KitException(
                        "Nadie respondió. Indicá %s: %s".formatted(option, ids(choices)));
            }
            String number = answer.isBlank() ? "1" : answer.strip();
            if (number.matches("\\d{1,3}")
                    && Integer.parseInt(number) >= 1
                    && Integer.parseInt(number) <= choices.size()) {
                return choices.get(Integer.parseInt(number) - 1);
            }
        }
    }

    private static KitException unknown(String option, String given, List<Choice> choices) {
        return new KitException(
                "«%s» no es válido para %s. Opciones: %s"
                        .formatted(given, option, ids(choices)));
    }

    private static String ids(List<Choice> choices) {
        return choices.stream().map(Choice::id).collect(Collectors.joining(", "));
    }
}
