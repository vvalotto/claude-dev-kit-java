package io.github.vvalotto.claudedevkit.install;

import io.github.vvalotto.claudedevkit.KitException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Perfil que se puede instalar.
 *
 * @param profile nombre y descripción
 * @param architecture patrón de arquitectura
 * @param layouts divisiones en módulos que admite, con la sugerida primero; vacía si no define
 */
record Offer(Choice profile, String architecture, List<Choice> layouts) {

    private static final String FOLDER = "skills/implement-us/customizations/";
    private static final String SIMPLEST = "generic-java";
    private static final String EXTENSION = ".json";
    private static final String DESCRIPTION = "description";
    private static final String DISPLAY_NAME = "display_name";

    /** Los perfiles, con el más simple primero: es el que queda si el usuario solo toca Enter. */
    static List<Offer> in(Map<String, byte[]> bundle) {
        return bundle.entrySet().stream()
                .filter(file -> file.getKey().startsWith(FOLDER))
                .filter(file -> file.getKey().endsWith(EXTENSION))
                .map(file -> read(file.getKey(), file.getValue()))
                .sorted(Comparator.comparing(offer -> !SIMPLEST.equals(offer.profile().id())))
                .toList();
    }

    private static Offer read(String path, byte[] content) {
        String id = path.substring(FOLDER.length(), path.length() - EXTENSION.length());
        try {
            JsonNode data = JsonMapper.shared().readTree(content);
            JsonNode metadata = data.path("profile_metadata");
            return new Offer(
                    choice(id, metadata),
                    data.at("/variables/architecture_pattern/default").asString(""),
                    layouts(data.path("module_layouts")));
        } catch (JacksonException error) {
            throw new KitException("El perfil " + id + " no es un JSON válido.", error);
        }
    }

    private static List<Choice> layouts(JsonNode data) {
        String suggested = data.path("suggested").asString("");
        List<Choice> layouts = new ArrayList<>();
        for (Map.Entry<String, JsonNode> option : data.path("options").properties()) {
            Choice choice = choice(option.getKey(), option.getValue());
            layouts.add(option.getKey().equals(suggested) ? 0 : layouts.size(), choice);
        }
        return List.copyOf(layouts);
    }

    private static Choice choice(String id, JsonNode data) {
        return new Choice(
                id,
                data.path(DISPLAY_NAME).asString(id),
                data.path(DESCRIPTION).asString(""));
    }
}
