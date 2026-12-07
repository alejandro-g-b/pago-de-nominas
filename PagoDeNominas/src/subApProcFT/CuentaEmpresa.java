package subApProcFT;

public class CuentaEmpresa {

    private int saldoCuenta;

    public CuentaEmpresa(int saldoCuenta){
        this.saldoCuenta = saldoCuenta;
    }

    public boolean realizarPago(int sueldo){
        if(this.saldoCuenta >= sueldo){
            this.saldoCuenta -= sueldo;
            return true;
        }
        return false;
    }

    public int saldoCuenta(){
        return this.saldoCuenta;
    }
}
