package io.github.vvalotto.claudedevkit.quality;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

/** Ocupa el lugar de CodeGuard: muestra el JSON que prepara el test y anota sus argumentos. */
public final class FakeCodeGuard {

    static final String ANSWER = "respuesta.json";
    static final String ARGUMENTS = "argumentos-codeguard.txt";

    private FakeCodeGuard() {}

    public static void main(String[] args) throws IOException {
        Files.writeString(Path.of(ARGUMENTS), String.join(" ", args));
        if (!Files.exists(Path.of(ANSWER))) {
            System.err.println("configuración inválida");
            System.exit(2);
        }
        System.out.println(Files.readString(Path.of(ANSWER)));
    }

    /** Arma un JAR ejecutable con esta clase. */
    static void install(Path jar) throws IOException {
        Files.createDirectories(jar.getParent());
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes()
                .put(Attributes.Name.MAIN_CLASS, FakeCodeGuard.class.getName());
        String resource = "/" + FakeCodeGuard.class.getName().replace('.', '/') + ".class";
        try (OutputStream file = Files.newOutputStream(jar);
                JarOutputStream out = new JarOutputStream(file, manifest);
                InputStream code = FakeCodeGuard.class.getResourceAsStream(resource)) {
            out.putNextEntry(new JarEntry(resource.substring(1)));
            code.transferTo(out);
        }
    }
}
