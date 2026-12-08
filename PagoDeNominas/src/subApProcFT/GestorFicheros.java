package subApProcFT;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
/*
       * Clase encargada de escribir las transferencias procesadas en los tres posibles ficheros de salida (internas, externas y sin saldo).
       * Parámetros del constructor: directorio de salida, nombre de los tres ficheros y delimitador.
       * Salidas: se crean los tres tipos de archivos (solo se crea el fichero se escribe alguna transferencia en él).
 */
public class GestorFicheros {
    private final Path rutaArchivoInternas;
    private final Path rutaArchivoExternas;
    private final Path rutaArchivoSinSaldo;
    private final String delimitador;

    /*
        * Constructor de la clase: guarda las rutas y borra los ficheros que pudieran quedar de una ejecución anterior.
        * Parámetros: directorio, nombres de los tres ficheros y delimitador.
        * Devuelve: nada.
    */
    public GestorFicheros(Path ruta, String nombreInternas, String nombreExternas, String nombreSinSaldo, String delimitador) throws IOException {
        this.rutaArchivoInternas = ruta.resolve(nombreInternas);
        this.rutaArchivoExternas = ruta.resolve(nombreExternas);
        this.rutaArchivoSinSaldo = ruta.resolve(nombreSinSaldo);
        this.delimitador = delimitador;

        //Se borran los archivos anteriores para no solapar las ejecuciones antiguas con las nuevas.
        Files.deleteIfExists(rutaArchivoInternas);
        Files.deleteIfExists(rutaArchivoExternas);
        Files.deleteIfExists(rutaArchivoSinSaldo);
    }

    /*
         * Método que abre el fichero de transferencias internas (lo crea si no existe), añade la transferencia y lo cierra.
         * Parámetros: transferencia procesada (la que se ha pagado).
         * Devuelve: nada.
     */
    public synchronized void escribirInterna(Transferencia transferencia) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(rutaArchivoInternas, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            // StandardOpenOption.CREATE crea el archivo si no existe y .APPEND añade contenido.

            escritor.write(transferencia.convertirTransferenciaLinea(delimitador));
            escritor.newLine();
        }
    }

    /*
         * Método que abre el fichero de transferencias externas (lo crea si no existe), añade la transferencia y lo cierra.
         * Parámetros: transferencia procesada (la que se ha pagado).
         * Devuelve: nada.
     */
    public synchronized void escribirExternas(Transferencia transferencia) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(rutaArchivoExternas, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            // StandardOpenOption.CREATE crea el archivo si no existe y .APPEND añade contenido.

            escritor.write(transferencia.convertirTransferenciaLinea(delimitador));
            escritor.newLine();
        }
    }

    /*
        * Método que abre el fichero de transferencias sin saldo (lo crea si no existe), añade la transferencia y lo cierra.
        * Parámetros: transferencia procesada, tanto interna como externa, que no ha sido pagada.
        * Devuelve: nada.
     */
    public synchronized void escribirSinSaldo(Transferencia transferencia) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(rutaArchivoSinSaldo, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            // StandardOpenOption.CREATE crea el archivo si no existe y .APPEND añade contenido.

            escritor.write(transferencia.convertirTransferenciaLinea(delimitador));
            escritor.newLine();
        }
    }
}
