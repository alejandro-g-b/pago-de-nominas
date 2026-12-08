package subApGenFT;

import utilidades.CodigosSalida;
import utilidades.Constantes;
import utilidades.GestorConfiguracion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

/*
      * Sub-aplicación que simula la recepción de un fichero de transferencias enviado por la empresa a su banco.
      * Entrada: ruta del directorio, nombre del fichero y número de transferencias a generar.
      * Salida: código de salida del proceso:
      *     0 = fichero generado correctamente;
      *     -1 = fichero creado con errores (simulado);
      *     -2 = fichero de transferencias ya creado;
      *     -3 = parámetros de entrada no válidos;
      *     -4 = error al cargar el archivo de configuración transferencias.properties
 */
public class SubApGenFT {

    /*
     * Método main.
     * Parámetros: los argumentos de entrada (String[] args), aunque los parametros se recogerán del flujo de entrada.
     * Devuelve: muestra por pantalla el código de salida correspondiente.
     */
    public static void main(String[] args) throws IOException {
        System.exit(ejecutar());
    }

    /*
     * Ejecuta los pasos de la sub-aplicación en orden.
     * Parámetros: ninguno.
     * Devuelve: el código de salida del programa.
     */
    private static int ejecutar() throws IOException {

        // Se leen los parámetros del flujo de entrada.
        BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String ruta = entrada.readLine();
        String nombre = entrada.readLine();
        String numeroTransferencias = entrada.readLine();

        if (ruta == null || nombre == null || numeroTransferencias == null) {
            System.err.println("Error: faltan parámetros.");
            return CodigosSalida.GEN_PARAMETROS_ENTRADA_NO_VALIDOS;
        }
        if (ruta.isBlank() || nombre.isBlank()) {
            System.err.println("Error: la ruta y el nombre no pueden estar vacíos.");
            return CodigosSalida.GEN_PARAMETROS_ENTRADA_NO_VALIDOS;
        }
        if (!numeroTransferencias.matches("^[1-9][0-9]*$")) { // Comprueba si la cadena contiene un solo número entero mayor que cero.
            System.err.println("Error: el número de transferencias debe ser un numero entero mayor que 0.");
            return CodigosSalida.GEN_PARAMETROS_ENTRADA_NO_VALIDOS;
        }

        // Se carga el archivo de configuración (.properties).
        GestorConfiguracion gestorConfiguracion;
        try {
            gestorConfiguracion = new GestorConfiguracion();
        } catch (IOException e) {
            System.err.println("Error al cargar el archivo .properties");
            return CodigosSalida.ERROR_ARCHIVO_CONFIGURACION;
        }

        try {

            // Se espera un tiempo aleatorio entre 1 y 5 segundos.
            esperarAleatorio();

            // Se simula el fallo de creación del archivo de transferencias con errores.
            if (simularFallo()) {
                System.err.println("El fichero de transferencias se ha generado con errores (fallo simulado).");
                return CodigosSalida.GEN_CREACION_FICHERO_TRANSFERENCIAS_CON_ERRORES;
            }

            // Se crea el archivo de transferencias.
            GeneradorFicheros generadorFicheros = new GeneradorFicheros(ruta, nombre, Integer.parseInt(numeroTransferencias), gestorConfiguracion);

            if(generadorFicheros.generarArchivoTransferencias()){
                System.out.println("El fichero de transferencias ha sido creado con éxito.");
            } else {
                System.err.println("El fichero de transferencias ya existía.");
                return CodigosSalida.GEN_FICHERO_TRANSFERENCIAS_YA_CREADO;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Error: la generación del archivo de transferencias fue interrumpida.");
            return CodigosSalida.GEN_GENERACION_INTERRUMPIDA;
        }
        return CodigosSalida.CORRECTO;
    }

    /*
     * Espera un tiempo aleatorio entre 1 y 5 segundos.
     * Parámetros: ninguno.
     * Devuelve: nada.
     */
    private static void esperarAleatorio() throws InterruptedException {
        long espera = ThreadLocalRandom.current().nextInt(Constantes.ESPERA_GENERACION_FICHERO_TRANSFERENCIAS_MIN,
                Constantes.ESPERA_GENERACION_FICHERO_TRANSFERENCIAS_MAX+1);
        Thread.sleep(espera);
    }

    /*
     * Simula que el fichero se construyó con errores: genera un número aleatorio entre
     * 1 y 100 y devuelve true si es menor o igual que 30.
     * Parámetros: ninguno.
     * Devuelve: true si se produce el fallo simulado; false si no.
     */
    private static boolean simularFallo(){
        int numero = ThreadLocalRandom.current().nextInt(1,101);
        return numero <= Constantes.PORCENTAJE_FALLO_CREAR_FICHERO;
    }
}
