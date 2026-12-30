package csvtool;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Lee y escribe archivos de texto en UTF-8. Es la única clase que toca el disco. */
public final class Archivos {

    private final Path carpeta;

    /**
     * Trabaja sobre una carpeta.
     *
     * @param carpeta desde donde se resuelven los nombres
     */
    public Archivos(Path carpeta) {
        this.carpeta = carpeta;
    }

    /**
     * Lee un archivo.
     *
     * @param nombre ruta del archivo
     * @return su contenido
     * @throws ErrorCsv si no existe o no se puede leer
     */
    public String leer(String nombre) {
        Path archivo = carpeta.resolve(nombre);
        if (!Files.exists(archivo)) {
            throw new ErrorCsv("No existe el archivo " + nombre);
        }
        try {
            return Files.readString(archivo);
        } catch (IOException error) {
            throw new ErrorCsv("No se pudo leer " + nombre, error);
        }
    }

    /**
     * Escribe un archivo. Si ya existe, lo reemplaza.
     *
     * @param nombre ruta del archivo
     * @param texto contenido
     * @throws ErrorCsv si no se puede escribir
     */
    public void escribir(String nombre, String texto) {
        try {
            Files.writeString(carpeta.resolve(nombre), texto);
        } catch (IOException error) {
            throw new ErrorCsv("No se pudo escribir " + nombre, error);
        }
    }
}
