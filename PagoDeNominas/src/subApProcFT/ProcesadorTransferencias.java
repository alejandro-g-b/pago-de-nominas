package subApProcFT;

import utilidades.Constantes;

import java.io.IOException;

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

    public ProcesadorTransferencias(int numero, GestorListaTransferencias gestor, CuentaEmpresa cuenta, GestorFicheros ficheros){
        this.numeroHilo = numero;
        this.gestorTransferencias = gestor;
        this.cuentaEmpresa = cuenta;
        this.gestorFicheros = ficheros;
    }

    @Override
    public void run() {
        Transferencia transferencia;
        while((transferencia = gestorTransferencias.obtenerSiguiente()) != null){
            try{
                if(transferencia.esInterna()){
                    Thread.sleep(Constantes.ESPERA_TRANSFERENCIA_INTERNA);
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
