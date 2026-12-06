package utilidades;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/*
    * Clase encargada de cargar y leer las propiedades del archivo de configuración "transferencias.properties".
    * Parámetros: ninguno en el constructor.
    * Devuelve: valores de la configuración o excepciones.
 */

public class GestorConfiguracion {

    private final static String RUTARECURSO = "./PagoDeNominas/src/transferencias.properties";
    private final Properties properties = new Properties();


    public GestorConfiguracion() throws IOException {
        Path ruta = Paths.get(RUTARECURSO);
        try(InputStreamReader lector = new InputStreamReader(Files.newInputStream(ruta), StandardCharsets.UTF_8) ){
            // Se devuelve un stream de bytes con InputStreamReader(ruta) y se convierte en un flujo de caracteres UTF-8.
            if(!Files.exists(ruta)){
                throw new FileNotFoundException("No se ha encontrado " + RUTARECURSO);
            }
            properties.load(lector);
            // Se lee el contenido del archivo con lector y se carga en memoria dentro de properties.
        }
    }

    /*
        * Devuelve el valor asociado a una clave.
        * Parámetros: la clave (String) de la propiedad a consultar.
        * Devuelve: el valor (String) de la propiedad o null si no existe.
     */
    public String getValor(String clave){
        return properties.getProperty(clave);
    }
}
