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
import java.util.List;
import java.util.Scanner;

public class ApPrinc {

    public static void main(String[] args) throws IOException {
        System.exit(ejecutar());
    }

    public static int ejecutar(){
        Scanner teclado = new Scanner(System.in);
        GestorConfiguracion gestorConfiguracion;

        try {
            gestorConfiguracion = new GestorConfiguracion();
        } catch (IOException e) {
            System.err.println("Error al cargar el archivo .properties");
            return CodigosSalida.ERROR_ARCHIVO_CONFIGURACION;
        }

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
        }

        // EJECUTAR SUB-PROGRAMAS

        String javaBin = dondeEstaJava();
        String rutaBaseProc, rutaBaseGen;
        try{
            rutaBaseProc = dondeEstaElClassSubApProcFT();
            rutaBaseGen = dondeEstaElClassSubApGenFT();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }

        try{
            // Lanzar el SubApProcFT
            List<String> comandoProc = List.of(javaBin,"-cp",rutaBaseProc, SubApProcFT.class.getName(), ruta, nombreFichero, numeroTransferencias, numeroHilos);
            ProcessBuilder pBProc = new ProcessBuilder(comandoProc);
            pBProc.redirectErrorStream(true); // La salida de errores del subprograma se une a la salida estándar.

            Process procesoProc;
            procesoProc = pBProc.start();

            // Lanzar el SubApGenFT
            List<String> comandoGen = List.of(javaBin,"-cp",rutaBaseGen, SubApGenFT.class.getName());
            ProcessBuilder pBGen = new ProcessBuilder(comandoGen);
            pBGen.redirectErrorStream(true); // La salida de errores del subprograma se une a la salida estándar.

            Process procesoGen;
            procesoGen = pBGen.start();

            enviarParametros(procesoGen,ruta,nombreFichero,numeroTransferencias);

            // LEER SALIDA SUBPROCESOS

            // Resultado de SubApGenFT
            mostrarSalidaSubProceso(procesoGen);
            int codigoSalidaGen = procesoProc.waitFor();

            if(codigoSalidaGen != CodigosSalida.CORRECTO){
                System.err.println("Error al crear el fichero de transferencias. Código salida sub-proceso: " + codigoSalidaGen);
                return CodigosSalida.PRINC_ERROR_CREAR_FICHERO;
            }

            System.out.println("El fichero de transferencias se ha creado correctamente.");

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

            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Error: el programa fue interrumpido. ");
            throw new RuntimeException(e);
        }
    }

    private static String dondeEstaJava(){
        String javaHome = System.getProperty("java.home");
        return javaHome + File.separator + "bin" + File.separator + "java";
    }

    private static String dondeEstaElClassSubApProcFT() throws URISyntaxException {
        Class<?> claseObjetivo = SubApProcFT.class;
        URL urlClase = claseObjetivo.getProtectionDomain().getCodeSource().getLocation();
        return new File(urlClase.toURI()).getAbsolutePath();
    }

    private static String dondeEstaElClassSubApGenFT() throws URISyntaxException {
        Class<?> claseObjetivo = SubApGenFT.class;
        URL urlClase = claseObjetivo.getProtectionDomain().getCodeSource().getLocation();
        return new File(urlClase.toURI()).getAbsolutePath();
    }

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
}
