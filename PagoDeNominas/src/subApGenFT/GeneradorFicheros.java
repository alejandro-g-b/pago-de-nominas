package subApGenFT;

import utilidades.Constantes;
import utilidades.GestorConfiguracion;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

/*
 * Clase encargada de crear el fichero de transferencias (csv) protegiéndolo con un fichero de
 * bloqueo mientras se escribe.
 * Parámetros del constructor: ruta del directorio, nombre del fichero, número de transferencias a generar y la configuración
 * (delimitador y nombre del fichero de bloqueo).
 * Salidas: ninguna (aparte de la creación del fichero).
 */
public class GeneradorFicheros {

    private static final Logger LOGGER = Logger.getLogger(GeneradorFicheros.class.getName());

    private final Path rutaDirectorio;
    private final Path rutaFicheroTransferencias;
    private final Path rutaFicheroBloqueo;
    private final int numeroTransferencias;
    private final String delimitador;

    /*
     * Constructor de la clase.
     * Parámetros: parametros (ruta, nombre, cantidad y configuración).
     * Devuelve: nada.
     */
    public GeneradorFicheros(String ruta, String nombre, int numeroTrasnferencias, GestorConfiguracion gestorConfiguracion){
        this.rutaDirectorio = Path.of(ruta);
        this.rutaFicheroTransferencias = rutaDirectorio.resolve(nombre);
        this.rutaFicheroBloqueo = rutaDirectorio.resolve(gestorConfiguracion.getValor("nombreArchivoBloqueo"));
        this.numeroTransferencias = numeroTrasnferencias;
        this.delimitador = gestorConfiguracion.getValor("delimitador");
    }

    /*
     * Genera el fichero de transferencias solo si no existe. Crea el bloqueo
     * justo antes de empezar y lo elimina al terminar.
     * Parámetros: ninguno.
     * Devuelve: true si se ha generado el fichero; false si ya existía.
     */
    public boolean generarArchivoTransferencias() throws IOException {

        // Si ya existe un fichero de transferencias no se crea uno nuevo.
        if(Files.exists(rutaFicheroTransferencias)){
            return false;
        }

        Files.createDirectories(rutaDirectorio); // Si la ruta indicada no existe se crea.
        if(!Files.exists(rutaFicheroBloqueo)){
            Files.createFile(rutaFicheroBloqueo); // Crear fichero de bloqueo si no existe.
        }

        System.out.println("Fichero de bloque creado");

        try(BufferedWriter escritor = Files.newBufferedWriter(rutaFicheroTransferencias, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW)){
            // Files.newBufferedWriter() permite crear un archivo con codificación UTF_8 con la opción de apertura de archivo StandardOpenOption.CREATE_NEW, creando el archivo solo si no existe.

            for(int i = 0; i < numeroTransferencias; i++){
                escritor.write(generarLinea());
                escritor.newLine();
                esperar();
            }

        } catch (IOException e) {
            Files.deleteIfExists(rutaFicheroTransferencias); // Borrar el archivo incompleto si hay algún fallo.
        throw new IOException("No se ha podido crear el fichero con las trasnferencias");
        } finally {
            Files.delete(rutaFicheroBloqueo); // Eliminar el archivo de bloqueo.
        }

        return true;
    }

    /*
     * Crea una transferencia usando el delimitador parametrizable y generando aleatoriamente un número de cuenta e importe.
     * Parámetros: ninguno.
     * Devuelve: un String con el valor de la transferencia.
     */
    private String generarLinea(){

        StringBuilder linea = new StringBuilder();

        linea.append(ThreadLocalRandom.current().nextInt(Constantes.PRIMER_NUMERO_TRANSFERENCIA_MIN,Constantes.PRIMER_NUMERO_TRANSFERENCIA_MAX+1));
        // ThreadLocalRandom.current().nextInt() permite generar un número aleatorio aislado al hilo actual.
        linea.append(ThreadLocalRandom.current().nextInt(10000000,99999999+1));
        linea.append(delimitador);

        int centimos = ThreadLocalRandom.current().nextInt(Constantes.IMPORTE_NOMINA_MIN, Constantes.IMPORTE_NOMINA_MAX + 1);
        double importe = (double) centimos / 100;
        linea.append(String.format(Locale.US,"%.2f", importe));
        // Formatear importe para que siempre muestre los dos decimales. Se usa Locale.US para que se use "." en vez de "," para separar los decimales.

        return linea.toString();
    }

    /*
     * Espera 10 ms entre la generación de una transferencia y la siguiente.
     * Parámetros: ninguno.
     * Devuelve: nada.
     */
    private void esperar(){
        try{
            Thread.sleep(Constantes.ESPERA_GENERACION_TRANSFERENCIAS);
        } catch (InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Generación de transferencias interrumpida.",e);
        }
    }
}
