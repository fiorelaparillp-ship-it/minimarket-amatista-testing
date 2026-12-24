package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import static org.openqa.selenium.support.locators.RelativeLocator.with;

// Page Object de servicios.html (guías 9, 10 y 12)
public class ServiciosPagina extends PaginaBase {

    public ServiciosPagina(WebDriver driver) { super(driver); }

    public ServiciosPagina abrir() {
        driver.manage().window().maximize();
        driver.get(direccion("servicios.html"));
        return this;
    }

    private WebElement e(String id) { return driver.findElement(By.id(id)); }
    public void clic(String id) { hacerClic(By.id(id)); }
    public String resultado() { return leerTexto(By.id("resultado")); }
    public String resumen() { return e("resumen").getText(); }
    public boolean marcado(String id) { return e(id).isSelected(); }

    public void elegirExtras(String... textos) {
        Select lista = new Select(e("extras"));
        lista.deselectAll();
        for (String t : textos) lista.selectByVisibleText(t);
    }
    public void subirFoto(String ruta) { e("foto").sendKeys(ruta); }

    // ----- alertas, ventanas y frame -----
    public Alert alerta(String boton) {
        clic(boton);
        return espera.until(ExpectedConditions.alertIsPresent());
    }
    public String tituloDeVentanaNueva(String disparador) {
        String principal = driver.getWindowHandle();
        clic(disparador);
        espera.until(ExpectedConditions.numberOfWindowsToBe(2));
        for (String v : driver.getWindowHandles()) {
            if (!v.equals(principal)) driver.switchTo().window(v);
        }
        espera.until(ExpectedConditions.titleContains("Ayuda"));
        String titulo = driver.getTitle();
        driver.close();
        driver.switchTo().window(principal);
        return titulo;
    }
    public String buscarEnFrame(String texto) {
        espera.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("marcoBuscador"));
        try {
            escribir(By.id("texto"), texto);
            clic("btnBuscar");
            return leerTexto(By.id("res"));
        } finally {
            driver.switchTo().defaultContent();
        }
    }

    // ----- ratón y captcha -----
    public void elegirHorarios() {
        new Actions(driver).moveToElement(e("zonaMenu")).perform();
        clic("horarios");
    }
    public void dobleClic() { new Actions(driver).doubleClick(e("doble")).perform(); }
    public void devolverProducto() {
        new Actions(driver).contextClick(e("derecho")).perform();
        clic("devolver");
    }
    public void arrastrarAlCarrito() { new Actions(driver).dragAndDrop(e("producto"), e("carrito")).perform(); }
    public void resolverCaptcha() {
        String[] n = e("pregunta").getText().split("\\+");
        int suma = Integer.parseInt(n[0].trim()) + Integer.parseInt(n[1].trim());
        escribir(By.id("respuesta"), String.valueOf(suma));
        clic("btnCaptcha");
    }

    // ----- localizadores relativos y ancestor -----
    public String botonDerechaDe(String id) {
        return driver.findElement(with(By.tagName("button")).toRightOf(e(id))).getText();
    }
    public String botonIzquierdaDe(String id) {
        return driver.findElement(with(By.tagName("button")).toLeftOf(e(id))).getText();
    }
    public String etiquetaCercaDe(String id) {
        return driver.findElement(with(By.tagName("label")).near(e(id))).getText();
    }
    public String seccionDe(String id) {
        return driver.findElement(By.xpath("//input[@id='" + id + "']/ancestor::fieldset/legend")).getText();
    }

    // ----- excepciones: try / catch / finally -----
    private String excepcionAl(Runnable accion) {
        String tipo = "ninguna";
        try {
            accion.run();
        } catch (WebDriverException ex) {
            tipo = ex.getClass().getSimpleName();
        } finally {
            driver.switchTo().defaultContent();
        }
        return tipo;
    }
    public String clicTapado() { return excepcionAl(() -> e("btnSuscribir").click()); }
    public String sinAlerta() { return excepcionAl(() -> driver.switchTo().alert().accept()); }
    public String frameInexistente() { return excepcionAl(() -> driver.switchTo().frame("marcoX")); }
    public String xpathMalEscrito() { return excepcionAl(() -> driver.findElement(By.xpath("//ul[@id='lista'"))); }
    public String elementoViejo() {
        WebElement item = driver.findElement(By.cssSelector("#lista li"));
        clic("btnActualizar");
        return excepcionAl(item::getText);
    }
}
