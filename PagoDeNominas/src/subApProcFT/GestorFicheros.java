package subApProcFT;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class GestorFicheros {
    private final Path rutaArchivoInternas;
    private final Path rutaArchivoExternas;
    private final Path rutaArchivoSinSaldo;
    private final String delimitador;

    public GestorFicheros(String ruta, String nombreInternas, String nombreExternas, String nombreSinSaldo, String delimitador) throws IOException {
        Path rutaDirectorio = Path.of(ruta);
        this.rutaArchivoInternas = rutaDirectorio.resolve(nombreInternas);
        this.rutaArchivoExternas = rutaDirectorio.resolve(nombreExternas);
        this.rutaArchivoSinSaldo = rutaDirectorio.resolve(nombreSinSaldo);
        this.delimitador = delimitador;

        //Se borran los archivos anteriores para no solapar las ejecuciones antiguas con las nuevas.
        Files.deleteIfExists(rutaArchivoInternas);
        Files.deleteIfExists(rutaArchivoExternas);
        Files.deleteIfExists(rutaArchivoSinSaldo);
    }

    public synchronized void escribirInterna(Transferencia transferencia) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(rutaArchivoInternas, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            // StandardOpenOption.CREATE crea el archivo si no existe y .APPEND añade contenido.

            escritor.write(transferencia.convertirTransferenciaLinea(delimitador));
            escritor.newLine();
        }
    }

    public synchronized void escribirExternas(Transferencia transferencia) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(rutaArchivoExternas, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            // StandardOpenOption.CREATE crea el archivo si no existe y .APPEND añade contenido.

            escritor.write(transferencia.convertirTransferenciaLinea(delimitador));
            escritor.newLine();
        }
    }

    public synchronized void escribirSinSaldo(Transferencia transferencia) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(rutaArchivoSinSaldo, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            // StandardOpenOption.CREATE crea el archivo si no existe y .APPEND añade contenido.

            escritor.write(transferencia.convertirTransferenciaLinea(delimitador));
            escritor.newLine();
        }
    }
}
