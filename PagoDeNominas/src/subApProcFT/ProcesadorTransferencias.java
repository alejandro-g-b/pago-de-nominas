package subApProcFT;

import utilidades.Constantes;

public class ProcesadorTransferencias implements Runnable {

    private final int numeroHilo;
    private final GestorListaTransferencias gestorTransferencias;
    private final CuentaEmpresa cuentaEmpresa;
    private final GestorFicheros gestorFicheros;

    private int transferenciasProcesadas = 0;
    private int internasProcesadas = 0;
    private int externasProcesadas = 0;
    private int sinSaldoProcesadas = 0;
    private int sumaImporteProcesadas = 0;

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



            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
