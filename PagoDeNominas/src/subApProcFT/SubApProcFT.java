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

/*
     * Subaplicación que simula el programa del banco que espera el fichero de transferencias y lo procesa con varios hilos, generando los ficheros
     * de transferencias internas, externas y sin saldo.
     * Entrada: argumentos de entrada (ruta del directorio, nombre del fichero de transferencias, número de transferencias esperadas y número de hilos).
     * Salida: por consola, el progreso durante la ejecución del programa, el resumen final y el código de salida del proceso:
     *  0 = ejecución correcta, fichero procesado correctamente.
     *  -1 = error al cargar el archivo de configuración (.properties).
     *  1 = parámetros de entrada no válidos.
     *  2 = error durante el procesamiento del fichero.
     *  3 = error, formato del fichero de transferencias no válido.
 */
public class SubApProcFT {

    /*
         * Método main.
         * Parámetros: los argumentos de entrada (String[] args).
         * Devuelve: muestra por pantalla el código de salida correspondiente.
     */
    public static void main(String[] args){
        System.exit(ejecutar(args));
    }

    /*
         * Método que ejecuta los pasos de la subaplicación en orden: valida los parámetros, carga el archivo de configuración, espera el archivo de transferencias,
         * lo lee y lo procesa con los hilos e imprime el resumen por pantalla.
         * Parámetros: args (ruta del directorio, nombre del archivo, número de transferencias y número de hilos).
         * Devuelve: el código de salida del programa.
     */
    public static int ejecutar(String[] args){

        // Se reciben y se validan los parámetros.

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

        // Se carga y se lee el archivo de configuración (.properties).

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

        // Se definen las rutas del archivo de transferencias y del archivo de bloqueo.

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

            // Se espera a que se cree el archivo de transferencias y se elimine el de bloqueo.
            esperarFicheroTransferencias(rutaFicheroTransferencias, rutaArchivoBloqueo);

            // Se guardan las transferencias del archivo en una colección para poder procesarlas.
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

            // Se genera aleatoriamente el saldo de la cuenta de la empresa.

            double saldoAleatorio = ThreadLocalRandom.current().nextDouble(Constantes.SALDO_ALEATORIO_EMPRESA_MIN,
                    Constantes.SALDO_ALEATORIO_EMPRESA_MAX +1);
            double saldoEmpesa = saldoAleatorio * listaTransferencias.size();

            CuentaEmpresa cuentaEmpresa = new CuentaEmpresa(saldoEmpesa);
            GestorListaTransferencias gestorListaTransferencias = new GestorListaTransferencias(listaTransferencias);
            GestorFicheros gestorFicheros = new GestorFicheros(rutaDirectorio,nombreArchivoInternas,nombreArchivoExternas,nombreArhivoSinSaldo,delimitador);

            // Se crean los procesadores (los "hilos").

            List<ProcesadorTransferencias> listaProcesadores = new ArrayList<ProcesadorTransferencias>();

            for(int i = 1; i <= Integer.parseInt(numeroHilos); i++){
                listaProcesadores.add(new ProcesadorTransferencias(i,gestorListaTransferencias,cuentaEmpresa,gestorFicheros));
            }

            // Se crea el pool con los hilos.

            ExecutorService poolHilos = Executors.newFixedThreadPool(listaProcesadores.size());
            for(ProcesadorTransferencias procesador : listaProcesadores){
                poolHilos.execute(procesador); // Se ejecutan todos los hilos.
            }
            poolHilos.shutdown(); // Se dejan de aceptar nuevas tareas y se terminan las ya enviadas.

            if(poolHilos.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS)){
                // Se espera a que todas las tareas se completen después de un .shutdown(). Como parametros se pasa el tiempo de espera y su unidad.
                System.out.println("Procesado el fichero de transferencias.");
                mostrarResultados(saldoEmpesa, cuentaEmpresa, listaProcesadores); // Se muestra el resumen general y de cada hilo.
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

    /*
         * Método que espera sin límite de tiempo a que exista el fichero de transferencias y deje de existir el de bloqueo.
         * Parámetros: la rutas del fichero de transferencias y del archivo de bloqueo.
         * Devuelve: nada.
     */
    private static void esperarFicheroTransferencias(Path rutaArchivoTransferencias, Path rutaArchivoBloqueo) throws InterruptedException {
        System.out.println("Esperando a que llegue el fichero de transferencias.");
        while(Files.exists(rutaArchivoBloqueo) || Files.notExists(rutaArchivoTransferencias)){
            Thread.sleep(Constantes.ESPERA_GENERACION_ARCHIVO_TRANSFERENCIA);
        }
        System.out.println("Ya ha llegado el archivo de transferencias.");
    }

    /*
         * Método que lee el fichero de transferencias y convierte cada línea en un objeto Transferencia (se guardan en una lista).
         * Parámetros: la ruta del fichero de transferencias y el delimitador.
         * Devuelve: lista de trasnferencias leídas.
     */
    private static List<Transferencia> leerFicheroTransferencias(Path rutaArchivo, String delimitador){
        List<Transferencia> listaTransferencias = new ArrayList<Transferencia>();

        try(BufferedReader lector = Files.newBufferedReader(rutaArchivo, StandardCharsets.UTF_8)){
            String linea;
            while((linea = lector.readLine()) != null){
                if(linea.isEmpty()){  // Si hay una línea en blanco se salta a la siguiente.
                    lector.readLine();
                }
                listaTransferencias.add(Transferencia.crearTransferencia(linea,delimitador));
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return listaTransferencias;
    }

    /*
         * Método que imprime por pantalla el resumen general y el de cada hilo. Los totales se calculan sumando los contadores de los hilos.
         * Parámetros: saldo inicial de la empresa, cuentaEmpresa, y la lista con los procesadores (los hilos).
         * Devuelve: nada.
     */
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
        System.out.println(" Importe total de las transferencias procesadas: " + String.format(Locale.US,"%.2f", importeTotalProcesado)); // Se formatea el resultado para que se muestre con dos decimales.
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
