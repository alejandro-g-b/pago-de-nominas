package subApGenFT;

import utilidades.GestorConfiguracion;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ThreadLocalRandom;

public class GeneradorFicheros {

    private final Path ruta;
    private final String nombre;
    private final int numeroTransferencias;
    private final String delimitador;

    public GeneradorFicheros(String ruta, String nombre, int numeroTrasnferencias, GestorConfiguracion gestorConfiguracion){
        this.ruta = Path.of(ruta);
        this.nombre = nombre;
        this.numeroTransferencias = numeroTrasnferencias;
        this.delimitador = gestorConfiguracion.getValor("delimitador");
    }

    public boolean generarArchivoTransferencias(){
        if(Files.exists(ruta)){
            return false;
        }
        try(BufferedWriter escritor = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW)){
            // Files.newBufferedWriter() permite crear un archivo con codificación UTF_8 con la opción de apertura de archivo StandardOpenOption.CREATE_NEW, creando el archivo solo si no existe.

            for(int i = 0; i < numeroTransferencias; i++){
                escritor.write(generarLinea());
                escritor.newLine();
                esperar();
            }

        } catch (IOException e) {
        throw new RuntimeException(e);
    }
        return true;
    }

    public void generarArchivoBloqueo(){

    }

    private String generarLinea(){

        StringBuilder linea = new StringBuilder();

        linea.append(ThreadLocalRandom.current().nextInt(1,3));
        // ThreadLocalRandom.current().nextInt() permite generar un numero aleatorio aislado al hilo actual.
        linea.append(ThreadLocalRandom.current().nextInt(10000000,99999999+1));
        linea.append(delimitador);
        linea.append(ThreadLocalRandom.current().nextInt(150000,300001)/100);

        return String.valueOf(linea);
    }

    private void esperar(){
        try{
            Thread.sleep(10);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
