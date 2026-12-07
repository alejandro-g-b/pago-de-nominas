package subApProcFT;

import java.util.List;

public class GestorListaTransferencias {

    private final List<Transferencia> listaTransferencias;
    private int indice = 0;

    public GestorListaTransferencias(List<Transferencia> lista){
        this.listaTransferencias = lista;
    }

    public synchronized Transferencia obtenerSiguiente(){
        if(indice < listaTransferencias.size()){
            return listaTransferencias.get(indice++);
        }
        return null;
    }
}
