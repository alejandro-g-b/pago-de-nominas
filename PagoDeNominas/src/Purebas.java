import utilidades.Constantes;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class Purebas {
    public static void main(String[] args){
        int centimos = ThreadLocalRandom.current().nextInt(Constantes.IMPORTE_NOMINA_MIN, Constantes.IMPORTE_NOMINA_MAX + 1);;
        double importe = (double) centimos / 100;
        System.out.println(importe);
        System.out.println(String.format(Locale.US,"%.2f", importe));
    }
}
