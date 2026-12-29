package io.github.vvalotto.claudedevkit.maven;

import io.github.vvalotto.claudedevkit.Xml;
import java.nio.file.Path;
import org.w3c.dom.Element;

/**
 * Módulo de un proyecto Maven.
 *
 * @param path carpeta, desde la raíz del proyecto; vacía si es la raíz
 * @param folder carpeta en el disco
 * @param pom contenido de su {@code pom.xml}
 */
public record Module(String path, Path folder, Element pom) {

    /** Busca un plugin por su nombre. */
    boolean declaresPlugin(String artifact) {
        return declares("plugin", artifact);
    }

    /** Busca una dependencia por su nombre. */
    boolean declaresDependency(String artifact) {
        return declares("dependency", artifact);
    }

    private boolean declares(String kind, String artifact) {
        return Xml.descendants(pom, kind).stream()
                .flatMap(item -> Xml.children(item, "artifactId").stream())
                .anyMatch(id -> id.getTextContent().strip().equals(artifact));
    }
}
