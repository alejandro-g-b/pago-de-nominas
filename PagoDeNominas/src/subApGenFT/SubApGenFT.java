package subApGenFT;

import utilidades.CodigosSalida;
import utilidades.Constantes;
import utilidades.GestorConfiguracion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;

public class SubApGenFT {
    public static void main(String[] args) throws IOException {

        BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String ruta = entrada.readLine();
        String nombre = entrada.readLine();
        String numeroTransferencias = entrada.readLine();

        if(ruta == null || nombre == null || numeroTransferencias == null){
            System.err.println("Error: faltan parámetros.");
            System.exit(CodigosSalida.PARAMETROS_ENTRADA_NO_VALIDOS);
        }
        if(ruta.isBlank() || nombre.isBlank()){
            System.err.println("Error: la ruta y el nombre no pueden estar vacíos.");
            System.exit(CodigosSalida.PARAMETROS_ENTRADA_NO_VALIDOS);
        }
        if(!numeroTransferencias.matches("^[1-9][0-9]*$")){ // Comprueba si la cadena contiene un solo número entero mayor que cero.
            System.err.println("Error: el número de transferencias debe ser un numero entero mayor que 0.");
            System.exit(CodigosSalida.PARAMETROS_ENTRADA_NO_VALIDOS);
        }

        GestorConfiguracion gestorConfiguracion;
        try{
            gestorConfiguracion = new GestorConfiguracion();
        } catch(IOException e){
            System.err.println("Error al cargar el archivo .properties");
            System.exit(CodigosSalida.ERROR_ARCHIVO_CONFIGURACION);
        }

        try{
            esperarAleatorio();

            if(simularFallo()){
                System.err.println("El fichero de transferencias se ha generado con errores.");
                System.exit(CodigosSalida.CREACION_FICHERO_TRANSFERENCIAS_CON_ERRORES);
            }

            GeneradorFicheros generadorFicheros = new GeneradorFicheros(ruta,nombre,Integer.parseInt(numeroTransferencias),gestorConfiguracion);

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static void esperarAleatorio() throws InterruptedException {
        long espera = ThreadLocalRandom.current().nextInt(Constantes.ESPERA_GENERACION_FICHERO_TRANSFERENCIAS_MIN,
                Constantes.ESPERA_GENERACION_FICHERO_TRANSFERENCIAS_MAX+1);
        Thread.sleep(espera);
    }

    private static boolean simularFallo(){
        int numero = ThreadLocalRandom.current().nextInt(1,101);
        return numero <= Constantes.PORCENTAJE_FALLO_CREAR_FICHERO;
    }
}
