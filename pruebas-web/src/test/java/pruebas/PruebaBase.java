package pruebas;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utilidades.Capturas;
import utilidades.Navegador;

// Todas las clases de prueba heredan de aquí:
// cada prueba empieza con un navegador nuevo, y al terminar se toma una captura y se cierra
public class PruebaBase {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void abrirNavegador() {
        driver = Navegador.abrir();
    }

    // TestNG entrega el resultado de la prueba (ITestResult): así sabemos si pasó o falló
    @AfterMethod(alwaysRun = true)
    public void cerrarNavegador(ITestResult resultado) {
        capturarResultado(resultado);
        if (driver != null) {
            driver.quit();
        }
    }

    // Captura con nombre  Clase.metodo[.datos].OK.png  o  .FALLO.png  en pruebas-web/capturas
    private void capturarResultado(ITestResult resultado) {
        boolean fallo = resultado.getStatus() == ITestResult.FAILURE;
        if (Capturas.modo().equals("fallos") && !fallo) {
            return;
        }
        String base = resultado.getTestClass().getRealClass().getSimpleName()
                + "." + resultado.getMethod().getMethodName() + datosDeLaPrueba(resultado);
        Capturas.borrar(base + (fallo ? ".OK" : ".FALLO"));      // quita la captura contraria de antes
        Capturas.tomar(driver, base + (fallo ? ".FALLO" : ".OK"));
    }

    // Las pruebas con DataProvider se ejecutan varias veces: se agregan sus datos al nombre
    private String datosDeLaPrueba(ITestResult resultado) {
        Object[] datos = resultado.getParameters();
        if (datos == null || datos.length == 0) {
            return "";
        }
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < Math.min(2, datos.length); i++) {
            String valor = String.valueOf(datos[i]);
            texto.append("-").append(valor.isBlank() ? "vacio" : valor);
        }
        return texto.toString();
    }
}
