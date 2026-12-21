package pruebas;

import basedatos.ConsultasBD;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.PaginaBase;

import java.sql.SQLException;
import java.time.Duration;
import java.util.List;

// Sesión 11: esperas implícitas, explícitas y fluidas.
// La página catalogo.html?lento=1 tarda 2 segundos en mostrar los productos (simula una red lenta).
public class EsperasTest extends PruebaBase {

    private static final By TARJETA = By.cssSelector(".tarjeta-producto");

    // Inicia sesión y abre el catálogo "lento"
    private void abrirCatalogoLento() {
        new LoginPagina(driver).abrir().iniciarSesion("carla", "1234").leerBienvenida();
        driver.get(PaginaBase.SITIO + "catalogo.html?lento=1");
    }

    @Test(groups = {"regresion"}, description = "SIN esperas: el elemento todavía no existe")
    public void sinEsperaFalla() {
        abrirCatalogoLento();
        // Las tarjetas aparecen 2 segundos DESPUÉS de abrir la página: buscar ya, falla
        Assert.assertThrows(NoSuchElementException.class, () -> driver.findElement(TARJETA));
    }

    @Test(groups = {"regresion"}, description = "Espera IMPLÍCITA: vale para todas las búsquedas del driver")
    public void esperaImplicita() {
        abrirCatalogoLento();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        long inicio = System.currentTimeMillis();
        WebElement tarjeta = driver.findElement(TARJETA);     // reintenta hasta 10 s
        long milisegundos = System.currentTimeMillis() - inicio;

        Assert.assertTrue(tarjeta.isDisplayed());
        Assert.assertTrue(milisegundos >= 500 && milisegundos < 8000,
                "Debió esperar un poco (esperó " + milisegundos + " ms)");
    }

    @Test(groups = {"regresion"}, description = "Espera EXPLÍCITA: espera una condición concreta")
    public void esperaExplicita() throws SQLException {
        abrirCatalogoLento();
        WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(10));

        List<WebElement> tarjetas = espera.until(
                ExpectedConditions.numberOfElementsToBeMoreThan(TARJETA, 0));
        espera.until(ExpectedConditions.invisibilityOfElementLocated(By.id("cargando")));

        Assert.assertEquals(tarjetas.size(), ConsultasBD.contarProductos());
    }

    @Test(groups = {"regresion"}, description = "Espera FLUIDA: define el tiempo, la frecuencia y qué ignorar")
    public void esperaFluida() {
        abrirCatalogoLento();
        FluentWait<org.openqa.selenium.WebDriver> espera = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))              // espera como máximo 10 s
                .pollingEvery(Duration.ofMillis(250))             // pregunta cada 250 ms
                .ignoring(NoSuchElementException.class);          // y no se queja mientras no exista

        WebElement tarjeta = espera.until(d -> d.findElement(TARJETA));
        Assert.assertTrue(tarjeta.isDisplayed());
    }
}
