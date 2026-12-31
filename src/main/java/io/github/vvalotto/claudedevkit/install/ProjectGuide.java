package io.github.vvalotto.claudedevkit.install;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Archivo {@code CLAUDE.md} inicial. Si el proyecto ya tiene uno, no se toca. */
final class ProjectGuide {

    private static final String TEXT =
            """
            # CLAUDE.md

            Orientación para Claude Code en este proyecto.

            ## Proyecto

            - **Perfil:** %s (`%s`)
            - **Arquitectura:** %s
            - **División en módulos:** %s

            ## Claude Dev Kit

            Instalado en `.claude/`. La configuración está en `.claude/config.json`.

            - `/implement-us`: implementa una historia de usuario
            - `/adapt-project`: crea un perfil propio si ninguno describe el proyecto
            - `/track-status`, `/track-pause`, `/track-resume`: tiempo de la historia en curso
            - `/track-report`, `/track-history`: reportes de tiempo
            - `.claude/kit --help`: comandos que usan los skills
            """;

    private ProjectGuide() {}

    /** Crea el archivo si no existe, e informa si lo creó. */
    static boolean create(Path project, Offer offer, Choice layout) throws IOException {
        Path file = project.resolve("CLAUDE.md");
        if (Files.exists(file)) {
            return false;
        }
        Files.writeString(
                file,
                TEXT.formatted(
                        offer.profile().title(),
                        offer.profile().id(),
                        offer.architecture().isEmpty() ? "sin definir" : offer.architecture(),
                        layout == null ? "la que indican los `pom.xml`" : layout.title()));
        return true;
    }
}
