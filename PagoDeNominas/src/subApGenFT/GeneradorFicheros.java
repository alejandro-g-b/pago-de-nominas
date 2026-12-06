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


public class GeneradorFicheros {

    private final Path rutaFicheroTransferencias;
    private final Path rutaFicheroBloqueo;
    private final int numeroTransferencias;
    private final String delimitador;

    public GeneradorFicheros(String ruta, String nombre, int numeroTrasnferencias, GestorConfiguracion gestorConfiguracion){
        Path rutaDirectorio = Path.of(ruta);
        this.rutaFicheroTransferencias = rutaDirectorio.resolve(nombre);
        this.rutaFicheroBloqueo = rutaDirectorio.resolve(gestorConfiguracion.getValor("nombreArchivoBloqueo"));
        this.numeroTransferencias = numeroTrasnferencias;
        this.delimitador = gestorConfiguracion.getValor("delimitador");
    }

    public boolean generarArchivoTransferencias() throws IOException {

        if(Files.exists(rutaFicheroTransferencias)){
            return false;
        }

        generarArchivoBloqueo();

        try(BufferedWriter escritor = Files.newBufferedWriter(rutaFicheroTransferencias, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW)){
            // Files.newBufferedWriter() permite crear un archivo con codificación UTF_8 con la opción de apertura de archivo StandardOpenOption.CREATE_NEW, creando el archivo solo si no existe.

            for(int i = 0; i < numeroTransferencias; i++){
                escritor.write(generarLinea());
                escritor.newLine();
                esperar();
            }

        } catch (IOException e) {
        throw new IOException("No se ha podido crear el fichero con las trasnferencias");
        } finally {
            Files.delete(rutaFicheroBloqueo);
        }

        return true;
    }

    public void generarArchivoBloqueo() throws IOException {
        Files.createFile(rutaFicheroBloqueo);
    }

    private String generarLinea(){

        StringBuilder linea = new StringBuilder();

        linea.append(ThreadLocalRandom.current().nextInt(Constantes.PRIMER_NUMERO_TRANSFERENCIA_MIN,Constantes.PRIMER_NUMERO_TRANSFERENCIA_MAX+1));
        // ThreadLocalRandom.current().nextInt() permite generar un numero aleatorio aislado al hilo actual.
        linea.append(ThreadLocalRandom.current().nextInt(10000000,99999999+1));
        linea.append(delimitador);

        int centimos = ThreadLocalRandom.current().nextInt(Constantes.IMPORTE_NOMINA_MIN, Constantes.IMPORTE_NOMINA_MAX + 1);
        double importe = (double) centimos / 100;
        linea.append(String.format(Locale.US,"%.2f", importe));
        // Formatear importe para que siempre muestre los dos decimales. Se usa Locale.US para que se use "." en vez de "," para separar los decimales.

        return linea.toString();
    }

    private void esperar(){
        try{
            Thread.sleep(Constantes.ESPERA_GENERACION_TRANSFERENCIAS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
