package utilidades;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.nio.file.Files;
import java.nio.file.Path;

// Abre el navegador (Sesión 7: Cross Browser). Si cambia de navegador, solo se cambia AQUÍ.
//   Por defecto Firefox. Para otro navegador: -Dnavegador=chrome   o   -Dnavegador=edge
//   Sin ventana (headless):                   -DsinVentana=true
public class Navegador {

    public static WebDriver abrir() {
        String nombre = System.getProperty("navegador", "firefox").toLowerCase();
        boolean sinVentana = Boolean.getBoolean("sinVentana");
        WebDriver driver;

        switch (nombre) {
            case "chrome":
                ChromeOptions opcionesChrome = new ChromeOptions();
                if (sinVentana) {
                    opcionesChrome.addArguments("--headless=new");
                }
                driver = new ChromeDriver(opcionesChrome);
                break;
            case "edge":
                driver = new EdgeDriver();
                break;
            default:
                usarGeckodriverLocal();
                FirefoxOptions opcionesFirefox = new FirefoxOptions();
                if (sinVentana) {
                    opcionesFirefox.addArguments("-headless");
                }
                driver = new FirefoxDriver(opcionesFirefox);
        }

        if (!sinVentana) {
            driver.manage().window().maximize();
        }
        return driver;
    }

    // Si existe drivers/geckodriver.exe lo usa; si no, Selenium Manager lo descarga solo
    private static void usarGeckodriverLocal() {
        boolean esWindows = System.getProperty("os.name").toLowerCase().contains("win");
        if (!esWindows) {
            return;
        }
        for (String ruta : new String[] {"drivers/geckodriver.exe",
                "pruebas-web/drivers/geckodriver.exe"}) {
            Path archivo = Path.of(ruta);
            if (Files.exists(archivo)) {
                System.setProperty("webdriver.gecko.driver",
                        archivo.toAbsolutePath().toString());
                return;
            }
        }
    }
}
