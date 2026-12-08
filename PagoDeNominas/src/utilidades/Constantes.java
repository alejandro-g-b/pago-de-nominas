package utilidades;

/*
     * Clase que almacena los valores constantes de la aplicación.
     * Parámetros: ninguno.
     * Devuelve: nada.
 */
public class Constantes {

    // Constantes para subApGenFT
    public static final int ESPERA_GENERACION_TRANSFERENCIAS = 10; // En milisegundos.
    public static final int PRIMER_NUMERO_TRANSFERENCIA_MIN = 1;
    public static final int PRIMER_NUMERO_TRANSFERENCIA_MAX = 2;
    public static final int IMPORTE_NOMINA_MIN = 150000; // En céntimos.
    public static final int IMPORTE_NOMINA_MAX = 300000; // En céntimos.
    public static final int ESPERA_GENERACION_FICHERO_TRANSFERENCIAS_MIN = 1000; // En milisegundos.
    public static final int ESPERA_GENERACION_FICHERO_TRANSFERENCIAS_MAX = 5000; // En milisegundos.
    public static final int PORCENTAJE_FALLO_CREAR_FICHERO = 30;

    // Constantes para subApProcFT
    public static final int ESPERA_TRANSFERENCIA_INTERNA = 1000; // En milisegundos.
    public static final int ESPERA_GENERACION_ARCHIVO_TRANSFERENCIA = 1000; // En milisegundos;
    public static final double SALDO_ALEATORIO_EMPRESA_MIN = 1500;
    public static final double SALDO_ALEATORIO_EMPRESA_MAX = 2700;
}
