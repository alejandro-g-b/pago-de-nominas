package utilidades;

/*
     * Clase que guarda los códigos de salida utilizados por los programas.
     * Parámetros: ninguno.
     * Devuelve: nada.
 */
public class CodigosSalida {

    // Comunes.
    public static final int CORRECTO = 0;
    public static final int ERROR_ARCHIVO_CONFIGURACION = -1;

    // Codigos de salida para SubApGenFT.
    public static final int GEN_CREACION_FICHERO_TRANSFERENCIAS_CON_ERRORES = -2;
    public static final int GEN_FICHERO_TRANSFERENCIAS_YA_CREADO = -3;
    public static final int GEN_PARAMETROS_ENTRADA_NO_VALIDOS = -4;
    public static final int GEN_GENERACION_INTERRUMPIDA = -5;

    // Codigos de salida para SubApProcFT.
    public static final int PROC_PARAMETROS_ENTRADA_NO_VALIDOS = 1;
    public static final int PROC_ERROR_PROCESAMIENTO_FICHERO = 2;
    public static final int PROC_FORMATO_FICHERO_ERRONEO = 3;

    // Codigos de salida para ApPrinc.
    public static final int PRINC_ERROR_CREAR_FICHERO = 4;
    public static final int PRINC_ERROR_PROCESAMIENTO_FICHERO = 5;
    public static final int PRINC_PARAMETROS_NO_VALIDOS = 6;
    public static final int PRINC_ERROR_INTERNO = 7;

}
