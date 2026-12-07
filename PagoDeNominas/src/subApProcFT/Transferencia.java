package subApProcFT;

import java.io.IOException;
import java.util.Locale;

public class Transferencia {
    private int numeroCuenta;
    private double importe;

    public Transferencia(int numeroCuenta, double importe){
        this.numeroCuenta = numeroCuenta;
        this.importe = importe;
    }

    public static Transferencia crearTransferencia(String lineaFichero, String delimitador){
        String[] subCadenas = lineaFichero.split(delimitador);
        return new Transferencia(Integer.parseInt(subCadenas[0].trim()), Double.parseDouble(subCadenas[1].trim()));
    }

    public boolean esInterna(){
        return numeroCuenta / 100000000 == 1;  // Al dividir el numero de cuenta entre 100.000.000 solo queda el primer número.
    }

   public String convertirTransferenciaLinea(String delimitador){
        return numeroCuenta + delimitador + String.format(Locale.US,"%.2f", importe);
        //Se formatea el importe a deducir para que aparezca siempre con dos decimales al escribir en fichero.
   }

   public double getImporte(){
        return this.importe;
   }
}
