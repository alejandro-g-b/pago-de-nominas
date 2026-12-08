package apPrinc;

import subApGenFT.SubApGenFT;
import subApProcFT.SubApProcFT;
import utilidades.CodigosSalida;
import utilidades.Constantes;
import utilidades.GestorConfiguracion;

import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/*
     * Programa principal: pide los datos al usuario, lanza SubApProcFT (espera a procesar el archivo de transferencias),
     * SubApGenFT (crea el fichero de transferencias) y muestra al usuario lo que va sucediendo. Si SubApGenFT falla, detiene SubApProcFT.
     * Entrada: por teclado, el nombre del fichero de transferencias, su ruta, el número de transferencias y el número de hilos.
     * Salida: por pantalla, la salida de los dos subprocesos y el código de salida del proceso:
     *  0 = ejecución correcta.
     *  -1 = error al cargar el archivo de configuración (.properties).
     *  4 = error al crear el fichero de transferencias.
     *  5 = error al procesar el fichero de transferencias.
     *  6 = parámetros introducidos no válidos.
     *  7 = error interno durante la ejecución de los dos subprogramas.
*/
public class ApPrinc {

    /*
        * Método main.
        * Parámetros: los argumentos de entrada (String[] args).
        * Devuelve: muestra por pantalla el código de salida correspondiente.
     */
    public static void main(String[] args) {
        System.exit(ejecutar());
    }

    /*
        * Método que ejecuta los pasos del programa principal en orden.
        * Parámetros: ninguno.
        * Devuelve: el código de salida del proceso.
     */
    public static int ejecutar(){

        // Se carga el archivo de configuración (.properties).
        GestorConfiguracion gestorConfiguracion;

        try {
            gestorConfiguracion = new GestorConfiguracion();
        } catch (IOException e) {
            System.err.println("Error al cargar el archivo .properties");
            return CodigosSalida.ERROR_ARCHIVO_CONFIGURACION;
        }

        // Se piden los datos al usuario.
        Scanner teclado = new Scanner(System.in);

        System.out.println("Introduce el nombre del fichero de transferencias: ");
        String nombreFichero = teclado.nextLine().strip();
        if(nombreFichero.isEmpty()){
            nombreFichero = gestorConfiguracion.getValor("nombrePorDefectoArchivoTransferencias");
        }

        System.out.println("Ruta donde se creará: ");
        String ruta = teclado.nextLine().strip();
        if(ruta.isEmpty()){
            ruta = gestorConfiguracion.getValor("rutaPorDefecto");
        }

        System.out.println("Número de transferencias a crear: ");
        String numeroTransferencias = teclado.nextLine().strip();

        System.out.println("Número de hilos a crear: ");
        String numeroHilos = teclado.nextLine().strip();

        if(!numeroTransferencias.matches("^[1-9][0-9]*$") || !numeroHilos.matches("^[1-9][0-9]*$")){
            System.err.println("Error: el número de transferencias y el de hilos deben de ser números enteros mayores que 0.");
            return CodigosSalida.PRINC_PARAMETROS_NO_VALIDOS;
        }

        // Se crea la ruta del fichero de transferencias.
        Path rutaFichero;
        try {
            rutaFichero = Path.of(ruta).resolve(nombreFichero);
        } catch (InvalidPathException e) {
            System.err.println("Error: la ruta del fichero no es válida");
            return CodigosSalida.PRINC_PARAMETROS_NO_VALIDOS;
        }

        // EJECUTAR SUB-PROGRAMAS

        String javaBin = dondeEstaJava(); // Se calcula la ruta del ejecutable de Java.
        String rutaBaseProc, rutaBaseGen;
        try{
            rutaBaseProc = dondeEstaElClassSubApProcFT();  // Se buscan los archivos .class de los subprogramas.
            rutaBaseGen = dondeEstaElClassSubApGenFT();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }



        Process procesoProc = null;
        Process procesoGen = null;

        try{
            // Lanzar el SubApProcFT
            // Se construye la llamada al subproceso SubApProcFT
            List<String> comandoProc = List.of(javaBin,"-cp",rutaBaseProc, SubApProcFT.class.getName(), ruta, nombreFichero, numeroTransferencias, numeroHilos);
            ProcessBuilder pBProc = new ProcessBuilder(comandoProc);
            pBProc.redirectErrorStream(true); // La salida de errores del subprograma se une a la salida estándar.
            procesoProc = pBProc.start(); // Se ejecuta el subproceso

            // Lanzar el SubApGenFT
            if(Files.notExists(rutaFichero)){ // Si ya existe un fichero de transferencias no se crea otro.
                List<String> comandoGen = List.of(javaBin,"-cp",rutaBaseGen, SubApGenFT.class.getName()); // Se construye la llamada al subproceso SubApGenFT
                ProcessBuilder pBGen = new ProcessBuilder(comandoGen);
                pBGen.redirectErrorStream(true); // La salida de errores del subprograma se une a la salida estándar.
                procesoGen = pBGen.start(); // Se ejecuta el subproceso

                enviarParametros(procesoGen,ruta,nombreFichero,numeroTransferencias); // Se envían los parámetros al subproceso SubApGenFT por el flujo de entrada.

                // Resultado de SubApGenFT
                mostrarSalidaSubProceso(procesoGen);
                int codigoSalidaGen = procesoGen.waitFor();

                if(codigoSalidaGen != CodigosSalida.CORRECTO){
                    detenerProceso(procesoProc);    // Si se produce un error al crear el fichero de transferencias se detiene el subproceso SubApProcFT.
                    System.err.println("Error al crear el fichero de transferencias. Código salida sub-proceso: " + codigoSalidaGen);
                    return CodigosSalida.PRINC_ERROR_CREAR_FICHERO;
                }
                System.out.println("El fichero de transferencias se ha creado correctamente.");
            } else {
                System.out.println("El fichero de transferencias ya existe. No se va a crear uno nuevo.");
            }

            // Resultado de SubApProcFT
            mostrarSalidaSubProceso(procesoProc);
            int codigoSalida = procesoProc.waitFor();

            if(codigoSalida != CodigosSalida.CORRECTO){
                System.err.println("Error al procesar el fichero de transferencias. Código salida sub-proceso: " + codigoSalida);
                return CodigosSalida.PRINC_ERROR_PROCESAMIENTO_FICHERO;
            }

            System.out.println("Se ha completado el pago de nóminas");
            return CodigosSalida.CORRECTO;

        } catch (IOException e) {
            System.err.println("Error al ejecutar los subprocesos.");
            return CodigosSalida.PRINC_ERROR_INTERNO;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Error: el programa fue interrumpido. ");
            return CodigosSalida.PRINC_ERROR_INTERNO;
        } finally {
            // Se cierran todos los subprocesos.
            if(procesoProc != null && procesoProc.isAlive()){
                procesoProc.destroyForcibly();
            }
            if(procesoGen != null && procesoGen.isAlive()){
                procesoGen.destroyForcibly();
            }
        }
    }

    /*
         * Método que calcula la ruta del ejecutable de Java que se está usando para lanzar los subprocesos.
         * Parámetros: ninguno.
         * Devuelve: la ruta completa del ejecutable "java".
     */
    private static String dondeEstaJava(){
        String javaHome = System.getProperty("java.home");
        return javaHome + File.separator + "bin" + File.separator + "java";
    }

    /*
        * Método que calcula la ruta del archivo .class del subproceso SubApProcFT.
        * Parámetros: ninguno.
        * Devuelve: la ruta del .class.
     */
    private static String dondeEstaElClassSubApProcFT() throws URISyntaxException {
        Class<?> claseObjetivo = SubApProcFT.class;
        URL urlClase = claseObjetivo.getProtectionDomain().getCodeSource().getLocation();
        return new File(urlClase.toURI()).getAbsolutePath();
    }

    /*
        * Método que calcula la ruta del archivo .class del subproceso SubApGenFT.
        * Parámetros: ninguno.
        * Devuelve: la ruta del .class.
     */
    private static String dondeEstaElClassSubApGenFT() throws URISyntaxException {
        Class<?> claseObjetivo = SubApGenFT.class;
        URL urlClase = claseObjetivo.getProtectionDomain().getCodeSource().getLocation();
        return new File(urlClase.toURI()).getAbsolutePath();
    }

    /*
     * Método que escribe en la entrada estándar de SubApGenFT los parámetros que necesita.
     * Parámetros: proceso (SubApGenFT), ruta del archivo de transferencias, su nombre y el número de transferencias.
     * Devuelve: nada.
     */
    private static void enviarParametros(Process proceso, String ruta, String nombreFichero, String numeroTransferencias) throws IOException {
        try(BufferedWriter escritor = new BufferedWriter(new OutputStreamWriter(proceso.getOutputStream(), StandardCharsets.UTF_8))){
            escritor.write(ruta);
            escritor.newLine();
            escritor.write(nombreFichero);
            escritor.newLine();
            escritor.write(numeroTransferencias);
            escritor.newLine();
        }
    }

    /*
        * Método que muestra por consola todo lo que escribe un subproceso.
        * Parámetros: el proceso cuya salida se quiere leer.
        * Devuelve: nada.
     */
    public static void mostrarSalidaSubProceso(Process proceso){
        try(BufferedReader lector = new BufferedReader(new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8))){
            String linea;
            while((linea = lector.readLine()) != null){
                System.out.println(linea);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*
        * Método que detiene forzosamente un subproceso (SubApProcFT si se produce un error al crear el fichero de transferencias).
        * Parámetros: el proceso que se quiere detener.
        * Devuelve: nada.
     */
    public static void detenerProceso(Process proceso) throws InterruptedException {
        proceso.destroy();
        if(!proceso.waitFor(5, TimeUnit.SECONDS)){ // Esperar un tiempo límite a que el proceso termine por sí solo antes de forzar su cierre.
            proceso.destroyForcibly();
        }
    }
}
