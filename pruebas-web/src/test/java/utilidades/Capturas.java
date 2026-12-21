package utilidades;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Capturas de pantalla automáticas: se guardan en  pruebas-web/capturas/
//
//   -Dcapturas=todas   (por defecto) captura cada prueba, pasen o fallen, y los pasos importantes
//   -Dcapturas=fallos  solo captura las pruebas que fallan
//   -Dcapturas=no      no captura nada
//
// Los nombres no llevan fecha: cada ejecución reemplaza a la anterior, así la carpeta
// siempre tiene la evidencia de la ÚLTIMA ejecución y no crece sin control.
public class Capturas {

    // Siempre dentro del módulo pruebas-web (ver Rutas)
    public static Path carpeta() {
        return Rutas.moduloPruebas().resolve("capturas");
    }

    public static String modo() {
        return System.getProperty("capturas", "todas").toLowerCase();
    }

    // Toma una captura del navegador y la guarda. Devuelve la ruta (o null si no se pudo o está desactivado).
    public static Path tomar(WebDriver driver, String nombre) {
        if (driver == null || modo().equals("no")) {
            return null;
        }
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path archivo = guardar(png, nombre);
            System.out.println("Captura guardada: " + archivo.toAbsolutePath().normalize());
            return archivo;
        } catch (Exception e) {
            // una captura que falla nunca debe hacer fallar la prueba
            System.out.println("No se pudo tomar la captura '" + nombre + "': " + e.getMessage());
            return null;
        }
    }

    // Captura de un PASO importante dentro de una prueba (solo en el modo "todas")
    public static Path paso(WebDriver driver, String nombre) {
        return modo().equals("todas") ? tomar(driver, nombre) : null;
    }

    public static Path guardar(byte[] png, String nombre) throws IOException {
        Path carpeta = carpeta();
        Files.createDirectories(carpeta);
        Path archivo = carpeta.resolve(limpiar(nombre) + ".png");
        Files.write(archivo, png);
        return archivo;
    }

    // Borra una captura vieja (por ejemplo la ".FALLO" de una ejecución anterior que ahora pasa)
    public static void borrar(String nombre) {
        try {
            Files.deleteIfExists(carpeta().resolve(limpiar(nombre) + ".png"));
        } catch (IOException e) {
            // no pasa nada si no se puede borrar
        }
    }

    // Deja solo letras, números, punto, guion y guion bajo (los demás caracteres no sirven en nombres de archivo)
    public static String limpiar(String texto) {
        String limpio = texto.replaceAll("[^A-Za-z0-9._-]+", "_");
        return limpio.length() > 120 ? limpio.substring(0, 120) : limpio;
    }
}
