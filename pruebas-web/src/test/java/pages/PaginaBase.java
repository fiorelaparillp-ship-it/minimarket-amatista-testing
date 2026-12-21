package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

// Lo que TODAS las páginas comparten: el driver, la espera y las acciones básicas
public class PaginaBase {

    protected WebDriver driver;
    protected WebDriverWait espera;

    public PaginaBase(WebDriver driver) {
        this.driver = driver;
        this.espera = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // La tienda corre con Spring Boot en el puerto 8080
    // (se puede cambiar al ejecutar: -Dsitio=http://otra-direccion:8080/)
    public static final String SITIO =
            System.getProperty("sitio", "http://localhost:8080/");

    // PAUSA entre acciones, en milisegundos, para poder VER lo que hace el navegador.
    // Por defecto 1000 (1 segundo). Para ir rápido: -Dpausa=0   Para ir más lento: -Dpausa=2500
    protected static final long PAUSA_MS = Long.getLong("pausa", 1000L);

    protected void pausa() {
        if (PAUSA_MS <= 0) {
            return;
        }
        try {
            Thread.sleep(PAUSA_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Dirección de una página de la aplicación
    protected String direccion(String archivo) {
        return SITIO + archivo;
    }

    // Escribir en un campo (espera a que se vea)
    protected void escribir(By localizador, String texto) {
        WebElement campo = espera.until(
                ExpectedConditions.visibilityOfElementLocated(localizador));
        campo.clear();
        campo.sendKeys(texto);
        pausa();
    }

    // Hacer clic (espera a que se pueda hacer clic)
    protected void hacerClic(By localizador) {
        pausa();   // se ve el botón ANTES de hacer clic
        espera.until(ExpectedConditions.elementToBeClickable(localizador)).click();
    }

    // Leer el texto de un elemento (espera a que se vea)
    protected String leerTexto(By localizador) {
        String texto = espera.until(
                ExpectedConditions.visibilityOfElementLocated(localizador)).getText();
        pausa();   // se alcanza a ver el resultado en pantalla
        return texto;
    }

    // ¿Existe el elemento? Maneja NoSuchElementException (Sesión 12) en vez de dejar que explote
    protected boolean existe(By localizador) {
        try {
            driver.findElement(localizador);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }
}
