package io.github.vvalotto.claudedevkit.maven;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Archivo Java de producción.
 *
 * @param path ruta desde la raíz del proyecto
 * @param module carpeta de su módulo; vacía si es la raíz
 * @param type ruta desde {@code src/main/java}, sin la extensión: {@code reservas/Reserva}
 */
public record JavaSource(String path, String module, String type) {

    private static final String FOLDER = "src/main/java/";
    private static final String EXTENSION = ".java";

    /**
     * Interpreta una ruta.
     *
     * @param path ruta desde la raíz del proyecto
     * @return el archivo, o vacío si no es código Java de producción
     */
    public static Optional<JavaSource> of(String path) {
        String clean = path.replace('\\', '/').replaceFirst("^\\./", "");
        int start = clean.indexOf(FOLDER);
        boolean ownFolder = start == 0 || start > 0 && clean.charAt(start - 1) == '/';
        if (!ownFolder || !clean.endsWith(EXTENSION)) {
            return Optional.empty();
        }
        String module = start == 0 ? "" : clean.substring(0, start - 1);
        String type =
                clean.substring(start + FOLDER.length(), clean.length() - EXTENSION.length());
        return Optional.of(new JavaSource(clean, module, type));
    }

    /**
     * Arma la ruta de una clase en un módulo.
     *
     * @param module carpeta del módulo
     * @param type ruta de la clase, sin extensión
     * @return el archivo donde debería estar
     */
    public static JavaSource in(String module, String type) {
        String prefix = module.isEmpty() ? "" : module + "/";
        return new JavaSource(prefix + FOLDER + type + EXTENSION, module, type);
    }

    /**
     * Informa el paquete.
     *
     * @return carpetas del paquete, separadas por barras
     */
    public String folder() {
        return type.contains("/") ? type.substring(0, type.lastIndexOf('/')) : "";
    }

    /**
     * Informa el nombre de la clase.
     *
     * @return nombre sin el paquete
     */
    public String name() {
        return type.substring(type.lastIndexOf('/') + 1);
    }

    /**
     * Indica si es un archivo que solo describe un paquete o un módulo de Java.
     *
     * @return si no contiene ninguna clase
     */
    public boolean isDescriptor() {
        return name().endsWith("-info");
    }

    /**
     * Informa dónde compila Maven su paquete.
     *
     * @param project raíz del proyecto
     * @return carpeta de las clases compiladas
     */
    public Path classes(Path project) {
        return project.resolve(module).resolve("target/classes").resolve(folder());
    }
}
