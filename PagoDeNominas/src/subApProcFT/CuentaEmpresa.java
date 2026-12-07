package subApProcFT;

public class CuentaEmpresa {

    private double saldoCuenta;

    public CuentaEmpresa(double saldoCuenta){
        this.saldoCuenta = saldoCuenta;
    }

    public synchronized boolean realizarPago(double sueldo){
        if(this.saldoCuenta >= sueldo){
            this.saldoCuenta -= sueldo;
            return true;
        }
        return false;
    }

    public synchronized double saldoCuenta(){
        return this.saldoCuenta;
    }

    public double getSaldoCuenta() {
        return saldoCuenta;
    }
}
