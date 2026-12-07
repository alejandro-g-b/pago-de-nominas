import subApProcFT.Transferencia;

public class Pruebas {
    public static void main(String[] args){

        Transferencia transferencia = Transferencia.crearTransferencia("262198823;2755.20", ";");
        System.out.println(transferencia.esInterna());
        System.out.println(transferencia.getNumeroCuenta());
        System.out.println(transferencia.getImporte());
    }
}
