package subApProcFT;

import java.util.List;

/*
     * Clase que gestiona el acceso compartido a la lista de transferencias y el reparto seguro de las transferencias a procesar.
     * Parámetros del constructor: la lista de transferencias leídas del fichero.
     * Salidas: la siguiente transferencia pendiente o null si no quedan más.
 */
public class GestorListaTransferencias {

    private final List<Transferencia> listaTransferencias;
    private int indice = 0;

    /*
        * Constructor de la clase.
        * Parámetros: una lista con transferencias a procesar.
        * Devuelve: nada.
     */
    public GestorListaTransferencias(List<Transferencia> lista){
        this.listaTransferencias = lista;
    }

    /*
        * Método que entrega la siguiente transferencia a procesar. Es synchronized para que dos hilos nunca puedan recibir la misma.
        * Parámetros: ninguno.
        * Devuelve: nada.
     */
    public synchronized Transferencia obtenerSiguiente(){
        if(indice < listaTransferencias.size()){
            return listaTransferencias.get(indice++);
        }
        return null;
    }
}
