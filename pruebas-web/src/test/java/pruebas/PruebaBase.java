package pruebas;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utilidades.Navegador;

// Todas las clases de prueba heredan de aquí:
// cada prueba empieza con un navegador nuevo y lo cierra al terminar
public class PruebaBase {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void abrirNavegador() {
        driver = Navegador.abrir();
    }

    @AfterMethod(alwaysRun = true)
    public void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }
}
