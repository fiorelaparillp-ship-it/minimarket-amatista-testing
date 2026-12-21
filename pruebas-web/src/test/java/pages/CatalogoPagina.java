package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;

// Page Object de catalogo.html (los productos se cargan DESPUÉS de abrir la página: hay que esperar)
public class CatalogoPagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By bienvenida = By.id("bienvenida");
    private final By buscador = By.id("buscador");
    private final By listaCategorias = By.id("categoria");
    private final By botonBuscar = By.id("btnBuscar");
    private final By resultado = By.id("resultado");
    private final By botonSalir = By.id("btnSalir");
    private final By tarjetas = By.cssSelector(".tarjeta-producto");

    public CatalogoPagina(WebDriver driver) {
        super(driver);
    }

    // Localizadores que dependen del nombre del producto (XPath con hermanos del <h3>)
    private By estadoDe(String producto) {
        return By.xpath("//h3[text()='" + producto + "']/following-sibling::span[contains(@class,'estado')]");
    }

    private By precioDe(String producto) {
        return By.xpath("//h3[text()='" + producto + "']/following-sibling::span[contains(@class,'precio')]");
    }

    private By botonDe(String producto) {
        return By.xpath("//h3[text()='" + producto + "']/following-sibling::button");
    }

    // 2. ACCIONES
    public CatalogoPagina abrir() {
        driver.get(direccion("catalogo.html"));
        return this;
    }

    public CatalogoPagina buscar(String texto) {
        escribir(buscador, texto);
        hacerClic(botonBuscar);
        return this;
    }

    public CatalogoPagina elegirCategoria(String nombre) {
        espera.until(ExpectedConditions.visibilityOfElementLocated(listaCategorias));
        new Select(driver.findElement(listaCategorias)).selectByVisibleText(nombre);
        hacerClic(botonBuscar);
        return this;
    }

    public CompraPagina agregar(String producto) {
        hacerClic(botonDe(producto));
        return new CompraPagina(driver);
    }

    public LoginPagina cerrarSesion() {
        hacerClic(botonSalir);
        return new LoginPagina(driver);
    }

    // 3. LECTURAS
    public String leerBienvenida() {
        return leerTexto(bienvenida);
    }

    // Espera a que aparezca al menos una tarjeta y cuenta todas las que hay
    public int contarProductos() {
        List<WebElement> lista = espera.until(
                ExpectedConditions.numberOfElementsToBeMoreThan(tarjetas, 0));
        return lista.size();
    }

    public String leerResultado() {
        return leerTexto(resultado);
    }

    public String leerEstado(String producto) {
        return leerTexto(estadoDe(producto));
    }

    public String leerPrecio(String producto) {
        return leerTexto(precioDe(producto));
    }

    public boolean sePuedeAgregar(String producto) {
        return espera.until(ExpectedConditions.visibilityOfElementLocated(botonDe(producto)))
                .isEnabled();
    }

    public List<String> leerCategorias() {
        espera.until(ExpectedConditions.visibilityOfElementLocated(listaCategorias));
        List<String> textos = new ArrayList<>();
        for (WebElement opcion : new Select(driver.findElement(listaCategorias)).getOptions()) {
            textos.add(opcion.getText());
        }
        return textos;
    }
}
