package subApProcFT;

import subApGenFT.SubApGenFT;
import utilidades.CodigosSalida;
import utilidades.Constantes;
import utilidades.GestorConfiguracion;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

public class SubApProcFT {

    private static final Logger LOGGER = Logger.getLogger(SubApGenFT.class.getName());

    public static void main(String[] args){
        ejecutar(args);
    }

    public static int ejecutar(String[] args){

        if(args.length != 4){
            System.err.println("Error: se esperaban 4 parámetros.");
            return CodigosSalida.PROC_PARAMETROS_ENTRADA_NO_VALIDOS;
        }

        String ruta = args[0].trim();
        String nombre = args[1].trim();
        String numeroTransferencias = args[2].trim();
        String numeroHilos = args[3].trim();

        if(ruta.isEmpty() || nombre.isEmpty() || numeroTransferencias.isEmpty() || numeroHilos.isEmpty()){
            System.err.println("Eror: los parámetros no pueden estar vacíos.");
            return CodigosSalida.PROC_PARAMETROS_ENTRADA_NO_VALIDOS;
        }

        if (!numeroTransferencias.matches("^[1-9][0-9]*$") || !numeroHilos.matches("^[1-9][0-9]*$")) {
            System.err.println("Error: el número de transferencias y el de hilos deben ser un numero entero mayor que 0.");
            return CodigosSalida.PROC_PARAMETROS_ENTRADA_NO_VALIDOS;
        }

        GestorConfiguracion gestorConfiguracion;
        try {
            gestorConfiguracion = new GestorConfiguracion();
        } catch (IOException e) {
            System.err.println("Error al cargar el archivo .properties");
            return CodigosSalida.ERROR_ARCHIVO_CONFIGURACION;
        }

        String delimitador = gestorConfiguracion.getValor("delimitador");
        String nombreArchivoBloqueo = gestorConfiguracion.getValor("nombreArchivoBloqueo");
        String nombreArchivoInternas = gestorConfiguracion.getValor("nombreArhivoTransferenciasInternas");
        String nombreArchivoExternas = gestorConfiguracion.getValor("nombreArhivoTransferenciasExternas");
        String nombreArhivoSinSaldo = gestorConfiguracion.getValor("nombreArhivoTransferenciasSinSaldo");

        if(delimitador == null || nombreArchivoBloqueo == null || nombreArchivoInternas == null ||
                nombreArchivoExternas == null || nombreArhivoSinSaldo == null){
            System.err.println("Error: faltan valores en el archivo transferencias.properties");
            return CodigosSalida.ERROR_ARCHIVO_CONFIGURACION;
        }

        Path rutaDirectorio, rutaFicheroTransferencias, rutaArchivoBloqueo;
        rutaDirectorio = Path.of(ruta);
        rutaFicheroTransferencias = rutaDirectorio.resolve(nombre);
        rutaArchivoBloqueo = rutaDirectorio.resolve(nombreArchivoBloqueo);

        try {
            esperarFicheroTransferencias(rutaFicheroTransferencias, rutaArchivoBloqueo);

            List<Transferencia> listaTransferencias = leerFicheroTransferencias(rutaFicheroTransferencias, delimitador);
            LOGGER.info("Procesando el fichero de transferencias.");

            double saldoAleatorio = ThreadLocalRandom.current().nextDouble(Constantes.SALDO_ALEATORIO_EMPRESA_MIN,
                    Constantes.SALDO_ALEATORIO_EMPRESA_MAX +1);
            double saldoEmpesa = saldoAleatorio * listaTransferencias.size();

            CuentaEmpresa cuentaEmpresa = new CuentaEmpresa(saldoEmpesa);
            GestorListaTransferencias gestorListaTransferencias = new GestorListaTransferencias(listaTransferencias);



        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static void esperarFicheroTransferencias(Path rutaArchivoTransferencias, Path rutaArchivoBloqueo) throws InterruptedException {
        LOGGER.info("Esperando a que llegue el fichero de transferencias.");
        while(Files.exists(rutaArchivoBloqueo) && Files.notExists(rutaArchivoTransferencias)){
            Thread.sleep(Constantes.ESPERA_GENERACION_ARCHIVO_TRANSFERENCIA);
        }
        LOGGER.info("Ya ha llegado el archivo de transferencias.");
    }

    private static List<Transferencia> leerFicheroTransferencias(Path rutaArchivo, String delimitador){
        List<Transferencia> listaTransferencias = new ArrayList<Transferencia>();

        try(BufferedReader lector = Files.newBufferedReader(rutaArchivo, StandardCharsets.UTF_8)){
            String linea;
            while((linea = lector.readLine()) != null){
                listaTransferencias.add(Transferencia.crearTransferencia(linea,delimitador));
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return listaTransferencias;
    }

}
