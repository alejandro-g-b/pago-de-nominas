package subApProcFT;

import subApGenFT.SubApGenFT;
import utilidades.CodigosSalida;

import java.util.logging.Logger;

public class SubApProcFT {

    private static final Logger LOGGER = Logger.getLogger(SubApGenFT.class.getName());

    public static void main(String[] args){
        ejecutar(args);
    }

    public static int ejecutar(String[] args){

        if(args.length != 4){
            System.err.println("Error: se esperaban 4 parámetros");
            return CodigosSalida.PROC_PARAMETROS_ENTRADA_NO_VALIDOS;
        }

        String ruta = args[0].trim();
        String nombre = args[1].trim();
        int numeroTransferencias
    }

}
