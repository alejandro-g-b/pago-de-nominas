import subApGenFT.GeneradorFicheros;
import utilidades.GestorConfiguracion;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Purebas {

    public static void main(String[] args) {
        String ruta = "C:\\Users\\aleja\\Documents\\PSP_PagoDeNominas\\PagoDeNominas\\src";
        String nombre = "transferencias_prueba.csv";
        int numTransferencias = 10;

        try {
            GestorConfiguracion config = new GestorConfiguracion();
            GeneradorFicheros generador = new GeneradorFicheros(ruta, nombre, numTransferencias, config);

            boolean generado = generador.generarArchivoTransferencias();
            System.out.println("Generado: " + generado);

            Path fichero = Path.of(ruta, nombre);
            if (Files.exists(fichero)) {
                System.out.println("--- Contenido ---");
                Files.lines(fichero).forEach(System.out::println);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

