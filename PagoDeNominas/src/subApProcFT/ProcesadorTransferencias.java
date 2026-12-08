package subApProcFT;

import utilidades.Constantes;

import java.io.IOException;

/*
     * Clase que gestiona la tarea que ejecuta cada hilo: se solicita una transferencia al gestor de una en una hasta que no queden, las procesa
     * y realiza sus cálculos (número de transferencias internas, externas, sin saldo y totales procesadas y el importe total procesado y pagodo).
     * Parámetros del constructor: número identificativo del hilo, y los gestores.
     * Salidas: los contadores de este hilo (getters).
 */
public class ProcesadorTransferencias implements Runnable {

    private final int numeroHilo;
    private final GestorListaTransferencias gestorTransferencias;
    private final CuentaEmpresa cuentaEmpresa;
    private final GestorFicheros gestorFicheros;

    private int transferenciasProcesadas = 0;
    private int internasProcesadas = 0;
    private int externasProcesadas = 0;
    private int sinSaldoProcesadas = 0;
    private double sumaImporteProcesadas = 0;
    private double sumaImportePagadas = 0;

    /*
        * Constructor de la clase.
        * Parámetros: identificador del hilo, gestor de la lista de transferencias, cuenta de la empresa y gestor de los ficheros.
        * Devuelve: nada.
     */
    public ProcesadorTransferencias(int numero, GestorListaTransferencias gestor, CuentaEmpresa cuenta, GestorFicheros ficheros){
        this.numeroHilo = numero;
        this.gestorTransferencias = gestor;
        this.cuentaEmpresa = cuenta;
        this.gestorFicheros = ficheros;
    }

    /*
        * Método que gestiona el cuerpo del hilo: procesa transferencias a través del GestorListaTransferencias, simula las validaciones si es interna, la
        * intenta pagar y la graba en su fichero correspondiente.
        * Parámetros: ninguno.
        * Devuelve: nada
     */
    @Override
    public void run() {
        Transferencia transferencia;
        while((transferencia = gestorTransferencias.obtenerSiguiente()) != null){
            try{
                if(transferencia.esInterna()){
                    Thread.sleep(Constantes.ESPERA_TRANSFERENCIA_INTERNA); // Simula las validaciones internas del banco.
                }

                double importeTransferencia = transferencia.getImporte();
                transferenciasProcesadas++;
                sumaImporteProcesadas += importeTransferencia;

                if(cuentaEmpresa.realizarPago(importeTransferencia)){
                    sumaImportePagadas +=importeTransferencia;
                    if(transferencia.esInterna()){
                        gestorFicheros.escribirInterna(transferencia);
                        internasProcesadas++;
                    } else {
                        gestorFicheros.escribirExternas(transferencia);
                        externasProcesadas++;
                    }
                } else {
                    gestorFicheros.escribirSinSaldo(transferencia);
                    sinSaldoProcesadas++;
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("El subproceso fue interrumpido", e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /*
         * Getters de los las cuentas realizadas por el hilo.
     */
    public int getNumeroHilo() {
        return numeroHilo;
    }

    public int getTransferenciasProcesadas() {
        return transferenciasProcesadas;
    }

    public int getInternasProcesadas() {
        return internasProcesadas;
    }

    public int getExternasProcesadas() {
        return externasProcesadas;
    }

    public int getSinSaldoProcesadas() {
        return sinSaldoProcesadas;
    }

    public double getSumaImporteProcesadas() {
        return sumaImporteProcesadas;
    }

    public double getSumaImportePagadas() {
        return sumaImportePagadas;
    }
}
