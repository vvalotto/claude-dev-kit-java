package io.github.vvalotto.claudedevkit.install;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CodeGuardJarTest {

    private static final byte[] CONTENT = "jar".getBytes(StandardCharsets.UTF_8);

    private HttpServer server;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext(
                "/codeguard.jar",
                exchange -> {
                    exchange.sendResponseHeaders(200, CONTENT.length);
                    exchange.getResponseBody().write(CONTENT);
                    exchange.close();
                });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void descargaLaVersionEsperada() {
        assertArrayEquals(CONTENT, jar("codeguard.jar", Hash.of(CONTENT)).download());
    }

    @Test
    void rechazaOtroContenido() {
        fails("no es el esperado", jar("codeguard.jar", "0"));
    }

    @Test
    void explicaComoSeguirSiFalla() {
        fails("respondió 404", jar("otro.jar", "0"));
        fails("usá --codeguard ARCHIVO", jar("otro.jar", "0"));
    }

    private static void fails(String expected, CodeGuardJar jar) {
        KitException error = assertThrows(KitException.class, jar::download);
        assertTrue(error.getMessage().contains(expected), error.getMessage());
    }

    private CodeGuardJar jar(String name, String hash) {
        int port = server.getAddress().getPort();
        return new CodeGuardJar(URI.create("http://127.0.0.1:" + port + "/" + name), hash);
    }
}
