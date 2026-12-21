package pruebas;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPagina;

import java.time.Duration;

// Sesión 12: las excepciones más comunes de Selenium, provocadas A PROPÓSITO y manejadas
public class ExcepcionesTest extends PruebaBase {

    @Test(groups = {"regresion"}, description = "NoSuchElementException: el elemento no existe")
    public void elementoInexistente() {
        new LoginPagina(driver).abrir();
        Assert.assertThrows(NoSuchElementException.class,
                () -> driver.findElement(By.id("noExiste")));
    }

    @Test(groups = {"regresion"}, description = "TimeoutException: la espera explícita se agota")
    public void esperaAgotada() {
        new LoginPagina(driver).abrir();
        WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(2));
        Assert.assertThrows(TimeoutException.class,
                () -> espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("noExiste"))));
    }

    @Test(groups = {"regresion"},
            description = "ElementNotInteractableException: el elemento está oculto")
    public void elementoNoInteractuable() {
        new LoginPagina(driver).abrir();
        WebElement campo = driver.findElement(By.id("usuario"));
        // ocultamos el campo con JavaScript y tratamos de escribir en él
        ((JavascriptExecutor) driver).executeScript("arguments[0].style.display='none'", campo);
        Assert.assertThrows(ElementNotInteractableException.class, () -> campo.sendKeys("carla"));
    }

    @Test(groups = {"regresion"}, description = "Manejo con try/catch: la prueba decide, no se cae")
    public void manejoConTryCatch() {
        new LoginPagina(driver).abrir();
        Assert.assertTrue(aparece(By.id("usuario"), 5), "El campo usuario debe aparecer");
        Assert.assertFalse(aparece(By.id("noExiste"), 2), "Este elemento no debe aparecer");
    }

    // Devuelve true si el elemento aparece a tiempo; false si se agota la espera
    private boolean aparece(By localizador, int segundos) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(segundos))
                    .until(ExpectedConditions.visibilityOfElementLocated(localizador));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
