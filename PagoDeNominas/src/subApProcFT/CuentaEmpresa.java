package subApProcFT;

/*
    * Clase que gestiona la cuenta bancaria de la empresa, compartida por todos los hilos.
    * Parámetros del constructor: saldo inicial de la empresa;
    * Salidas: un boolean si se pudo pagar una transferencia (intentarPagar) y el saldo actual (getSaldo).
 */
public class CuentaEmpresa {

    private double saldoCuenta;

    /*
        * Constructor de la clase.
        * Parámetros: saldo inicial de la empresa.
        * Devuelve: nada.
     */
    public CuentaEmpresa(double saldoCuenta){
        this.saldoCuenta = saldoCuenta;
    }

    /*
        * Método que intenta pagar una transferencia. Comprueba si hay saldo suficiente para realizar la operación y, si lo hay, deduce el importe de la
        * transferencia del saldo de la cuenta.
        * Parámetros: el importe a deducir.
        * Devuelve: true si había saldo para realizar la operación y se ha descontado, false si no hay saldo suficiente.
     */
    public synchronized boolean realizarPago(double sueldo){
        if(this.saldoCuenta >= sueldo){
            this.saldoCuenta -= sueldo;
            return true;
        }
        return false;
    }

    /*
        * Método que devuelve el saldo actual de la empresa;
        * Parámetros: ninguno.
        * Devuelve: el saldo.
     */
    public double getSaldoCuenta() {
        return saldoCuenta;
    }
}
