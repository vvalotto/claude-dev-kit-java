package io.github.vvalotto.claudedevkit.install;

import io.github.vvalotto.claudedevkit.KitException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Descarga de CodeGuard. La huella asegura que sea exactamente la versión probada. */
record CodeGuardJar(URI address, String hash) {

    static final CodeGuardJar SUPPORTED =
            new CodeGuardJar(
                    URI.create(
                            "https://github.com/vvalotto/software_limpio_java/releases/download/"
                                    + "v0.1.0/codeguard.jar"),
                    "2bb4209b5d3261d8d24e1d084a1f0521056ecb49aaf4aae6acab67d4d8ec36e4");

    private static final Duration LIMIT = Duration.ofMinutes(5);
    private static final int OK = 200;

    byte[] download() {
        try (HttpClient client =
                HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()) {
            HttpRequest request = HttpRequest.newBuilder(address).timeout(LIMIT).build();
            HttpResponse<byte[]> answer =
                    client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (answer.statusCode() != OK) {
                throw failure("respondió " + answer.statusCode(), null);
            }
            if (!Hash.of(answer.body()).equals(hash)) {
                throw failure("el archivo no es el esperado", null);
            }
            return answer.body();
        } catch (IOException error) {
            throw failure(error.toString(), error);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw failure("se interrumpió", error);
        }
    }

    private KitException failure(String reason, Exception cause) {
        return new KitException(
                "No se pudo descargar CodeGuard de %s: %s. Bajalo a mano y usá --codeguard ARCHIVO."
                        .formatted(address, reason),
                cause);
    }
}
