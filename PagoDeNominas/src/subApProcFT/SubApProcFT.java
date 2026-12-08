package subApProcFT;

import utilidades.CodigosSalida;
import utilidades.Constantes;
import utilidades.GestorConfiguracion;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class SubApProcFT {


    public static void main(String[] args){
        System.exit(ejecutar(args));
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
        String nombreArchivoInternas = gestorConfiguracion.getValor("nombreArchivoTransferenciasInternas");
        String nombreArchivoExternas = gestorConfiguracion.getValor("nombreArhivoTransferenciasExternas");
        String nombreArhivoSinSaldo = gestorConfiguracion.getValor("nombreArhivoTransferenciasSinSaldo");

        if(delimitador == null || nombreArchivoBloqueo == null || nombreArchivoInternas == null ||
                nombreArchivoExternas == null || nombreArhivoSinSaldo == null){
            System.err.println("Error: faltan valores en el archivo transferencias.properties");
            return CodigosSalida.ERROR_ARCHIVO_CONFIGURACION;
        }

        Path rutaDirectorio, rutaFicheroTransferencias, rutaArchivoBloqueo;
        try{
            rutaDirectorio = Path.of(ruta);
            rutaFicheroTransferencias = rutaDirectorio.resolve(nombre);
            rutaArchivoBloqueo = rutaDirectorio.resolve(nombreArchivoBloqueo);
        } catch(InvalidPathException e){
            System.err.println("Error: la ruta del fichero no es válida");
            return CodigosSalida.PROC_PARAMETROS_ENTRADA_NO_VALIDOS;
        }

        try {
            esperarFicheroTransferencias(rutaFicheroTransferencias, rutaArchivoBloqueo);

            List<Transferencia> listaTransferencias;
            try{
                listaTransferencias = leerFicheroTransferencias(rutaFicheroTransferencias, delimitador);
            } catch(IllegalArgumentException e){
                System.err.println("Fichero de transferencias con formato no válido");
                return CodigosSalida.PROC_FORMATO_FICHERO_ERRONEO;
            }

            if(listaTransferencias.isEmpty()){
                System.err.println("El fichero de transferencias está vacío.");
                return CodigosSalida.PROC_FORMATO_FICHERO_ERRONEO;
            }

            System.out.println("Procesando el fichero de transferencias.");

            // -----------------------------------

            double saldoAleatorio = ThreadLocalRandom.current().nextDouble(Constantes.SALDO_ALEATORIO_EMPRESA_MIN,
                    Constantes.SALDO_ALEATORIO_EMPRESA_MAX +1);
            double saldoEmpesa = saldoAleatorio * listaTransferencias.size();

            CuentaEmpresa cuentaEmpresa = new CuentaEmpresa(saldoEmpesa);
            GestorListaTransferencias gestorListaTransferencias = new GestorListaTransferencias(listaTransferencias);
            GestorFicheros gestorFicheros = new GestorFicheros(rutaDirectorio,nombreArchivoInternas,nombreArchivoExternas,nombreArhivoSinSaldo,delimitador);

            List<ProcesadorTransferencias> listaProcesadores = new ArrayList<ProcesadorTransferencias>();

            for(int i = 1; i <= Integer.parseInt(numeroHilos); i++){
                listaProcesadores.add(new ProcesadorTransferencias(i,gestorListaTransferencias,cuentaEmpresa,gestorFicheros));
            }

            ExecutorService poolHilos = Executors.newFixedThreadPool(listaProcesadores.size());
            for(ProcesadorTransferencias procesador : listaProcesadores){
                poolHilos.execute(procesador);
            }
            poolHilos.shutdown(); // Se dejan de aceptar nuevas tareas y se terminan las ya enviadas.

            if(poolHilos.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS)){
                // Se espera a que todas las tareas se completen después de un .shutdown(). Como parametros se pasa el tiempo de espera y su unidad.
                System.out.println("Procesado el fichero de transferencias.");
                mostrarResultados(saldoEmpesa, cuentaEmpresa, listaProcesadores);
                return CodigosSalida.CORRECTO;

            } else {
                return CodigosSalida.PROC_ERROR_PROCESAMIENTO_FICHERO;
            }

        } catch (InterruptedException | IOException e) {
            Thread.currentThread().interrupt();
            System.err.println("Error: el procesamiento del fichero fue interrumpido");
            return CodigosSalida.PROC_ERROR_PROCESAMIENTO_FICHERO;
        }
    }

    private static void esperarFicheroTransferencias(Path rutaArchivoTransferencias, Path rutaArchivoBloqueo) throws InterruptedException {
        System.out.println("Esperando a que llegue el fichero de transferencias.");
        while(Files.exists(rutaArchivoBloqueo) || Files.notExists(rutaArchivoTransferencias)){
            Thread.sleep(Constantes.ESPERA_GENERACION_ARCHIVO_TRANSFERENCIA);
        }
        System.out.println("Ya ha llegado el archivo de transferencias.");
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

    private static void mostrarResultados(double saldoEmpesa, CuentaEmpresa cuentaEmpresa, List<ProcesadorTransferencias> listaProcesadores) {
        int transferenciasProcesadas = 0;
        int transferenciasInternasProcesadas = 0;
        int transferenciasExternasProcesadas = 0;
        int transferenciasSinSaldoProcesadas = 0;
        double importeTotalProcesado = 0;
        double importeTotalPagado = 0;

        for(ProcesadorTransferencias procesador : listaProcesadores){
            transferenciasProcesadas += procesador.getTransferenciasProcesadas();
            transferenciasInternasProcesadas += procesador.getInternasProcesadas();
            transferenciasExternasProcesadas += procesador.getExternasProcesadas();
            transferenciasSinSaldoProcesadas += procesador.getSinSaldoProcesadas();
            importeTotalProcesado += procesador.getSumaImporteProcesadas();
            importeTotalPagado += procesador.getSumaImportePagadas();
        }
        System.out.println("----------------------------------------------------------------");
        System.out.println("Resumen del procesamiento general:");
        System.out.println(" Saldo inicial de la cuenta: " + String.format(Locale.US,"%.2f", saldoEmpesa));
        System.out.println(" Número de transferencias procesadas: " + transferenciasProcesadas);
        System.out.println(" Número de transferencias internas: " + transferenciasInternasProcesadas);
        System.out.println(" Número de transferencias externas: " + transferenciasExternasProcesadas);
        System.out.println(" Número de transferencias sin saldo: " + transferenciasSinSaldoProcesadas);
        System.out.println(" Número de transferencias pagadas: " + (transferenciasInternasProcesadas + transferenciasExternasProcesadas));
        System.out.println(" Importe total de las transferencias procesadas: " + String.format(Locale.US,"%.2f", importeTotalProcesado));
        System.out.println(" Importe total de las transferencias pagadas: " + String.format(Locale.US,"%.2f", importeTotalPagado));
        System.out.println(" Saldo final de la cuenta: " + String.format(Locale.US,"%.2f", cuentaEmpresa.getSaldoCuenta()));
        System.out.println("----------------------------------------------------------------");

        for (ProcesadorTransferencias procesador : listaProcesadores) {
            System.out.println("Resumen del procesamiento del procesador " + procesador.getNumeroHilo() + ":");
            System.out.println(" Número de transferencias procesadas: " + procesador.getTransferenciasProcesadas());
            System.out.println(" Número de transferencias internas: " + procesador.getInternasProcesadas());
            System.out.println(" Número de transferencias externas: " + procesador.getExternasProcesadas());
            System.out.println(" Número de transferencias sin saldo: " + procesador.getSinSaldoProcesadas());
            System.out.println(" Número de transferencias pagadas: " + (procesador.getInternasProcesadas() + procesador.getExternasProcesadas()));
            System.out.println(" Importe de las transferencias procesadas: " + String.format(Locale.US,"%.2f", procesador.getSumaImporteProcesadas()));
            System.out.println(" Importe total de las transferencias pagadas: " + String.format(Locale.US,"%.2f", procesador.getSumaImportePagadas()));
            System.out.println("----------------------------------------------------------------");
        }
    }
}
