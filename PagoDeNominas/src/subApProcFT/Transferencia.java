package subApProcFT;

import java.util.Locale;

/*
        * Clase que sirve como modelo de una transferencia: número de cuenta del empleado e importe.
        * Parámetros del constructor: número de cuenta (9 dígitos) e importe.
        * Salidas: ninguna.
 */
public class Transferencia {
    private int numeroCuenta;
    private double importe;

    /*
         * Constructor de la clase.
         * Parámetros: número de cuenta e importe.
     */
    public Transferencia(int numeroCuenta, double importe){
        this.numeroCuenta = numeroCuenta;
        this.importe = importe;
    }

    /*
         * Método que crea una transferencia a partir de una línea del fichero.
         * Parámetros: la línea del fichero y el delimitador (el carácter que separa los campos).
         * Devuelve: nada.
     */
    public static Transferencia crearTransferencia(String lineaFichero, String delimitador){
        String[] subCadenas = lineaFichero.split(delimitador);

        if(subCadenas.length != 2 || !(subCadenas[0].matches("^[12][0-9]{8}$")) || Double.parseDouble(subCadenas[1]) <= 0){
            throw new IllegalArgumentException("Transferencia con formato erroneo.");
        }

        return new Transferencia(Integer.parseInt(subCadenas[0].trim()), Double.parseDouble(subCadenas[1].trim()));
    }

    /*
         * Método que indica si la transferencia es interna (el número de cuenta empieza por 1) o externa (empieza por 2).
         * Parámetros: ninguno.
         * Devuelve: true si es interna; false si es externa;
     */
    public boolean esInterna(){
        return numeroCuenta / 100000000 == 1;  // Al dividir el número de cuenta entre 100.000.000 solo queda el primer dígito.
    }

    /*
         * Método que convierte la transferencia a una cadena de texto que simula una línea del fichero de transferencias (con el mismo formato).
         * Parámetros: delimitador.
         * Devuelve: la transferencia en línea de texto.
     */
   public String convertirTransferenciaLinea(String delimitador){
        return numeroCuenta + delimitador + String.format(Locale.US,"%.2f", importe);
        //Se formatea el importe a deducir para que aparezca siempre con dos decimales al escribir en fichero.
   }

   /*
        * Método que devuelve el importe de una transferencia.
        * Parámetros: nada;
        * Devuelve: el importe.
    */
   public double getImporte(){
        return this.importe;
   }
}
