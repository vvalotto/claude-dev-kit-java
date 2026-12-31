package servicio.suscripciones.adapters.gateways;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import servicio.suscripciones.usecases.ports.AvisoNoEnviado;
import servicio.suscripciones.usecases.ports.Avisos;

/** Escribe cada aviso en un renglón de un archivo, en lugar de mandar un correo. */
public class AvisosEnArchivo implements Avisos {

    private final Path archivo;

    /** Recibe el archivo. Si no existe, lo crea con el primer aviso. */
    public AvisosEnArchivo(Path archivo) {
        this.archivo = archivo.toAbsolutePath();
    }

    @Override
    public void alta(String email, String plan) {
        escribir(email + ": tu suscripción " + plan + " está activa");
    }

    @Override
    public void baja(String email) {
        escribir(email + ": tu suscripción se canceló");
    }

    private void escribir(String aviso) {
        try {
            Files.createDirectories(archivo.getParent());
            Files.writeString(
                    archivo, aviso + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException error) {
            throw new AvisoNoEnviado(error);
        }
    }
}
