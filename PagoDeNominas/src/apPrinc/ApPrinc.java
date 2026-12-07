package apPrinc;

import utilidades.CodigosSalida;
import utilidades.Constantes;
import utilidades.GestorConfiguracion;

import java.io.IOException;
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


    }
}
