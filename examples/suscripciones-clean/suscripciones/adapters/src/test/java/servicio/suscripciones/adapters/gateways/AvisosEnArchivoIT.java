package servicio.suscripciones.adapters.gateways;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import servicio.suscripciones.usecases.ports.AvisoNoEnviado;

class AvisosEnArchivoIT {

    @TempDir private Path carpeta;

    @Test
    void agregaUnRenglonPorAviso() throws IOException {
        Path archivo = carpeta.resolve("nueva/avisos.txt");

        new AvisosEnArchivo(archivo).alta("ana@mail.com", "basico");
        new AvisosEnArchivo(archivo).baja("ana@mail.com");

        assertEquals(
                List.of(
                        "ana@mail.com: tu suscripción basico está activa",
                        "ana@mail.com: tu suscripción se canceló"),
                Files.readAllLines(archivo));
    }

    @Test
    void siNoPuedeEscribirLoInforma() {
        AvisosEnArchivo avisos = new AvisosEnArchivo(carpeta);

        var error = assertThrows(AvisoNoEnviado.class, () -> avisos.baja("ana@mail.com"));

        assertInstanceOf(IOException.class, error.getCause());
    }
}
