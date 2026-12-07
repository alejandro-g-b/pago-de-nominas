package subApProcFT;

public class CuentaEmpresa {

    private int saldoCuenta;

    public CuentaEmpresa(int saldoCuenta){
        this.saldoCuenta = saldoCuenta;
    }

    public synchronized boolean realizarPago(int sueldo){
        if(this.saldoCuenta >= sueldo){
            this.saldoCuenta -= sueldo;
            return true;
        }
        return false;
    }

    public synchronized int saldoCuenta(){
        return this.saldoCuenta;
    }
}
