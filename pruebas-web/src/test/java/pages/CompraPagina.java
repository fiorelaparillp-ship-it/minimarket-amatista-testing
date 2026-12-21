package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;

// Page Object de compra.html (elegir cantidad, ver el total y confirmar)
public class CompraPagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By producto = By.id("producto");
    private final By listaCantidad = By.id("cantidad");
    private final By subtotal = By.id("subtotal");
    private final By descuento = By.id("descuento");
    private final By igv = By.id("igv");
    private final By total = By.id("total");
    private final By botonConfirmar = By.id("btnConfirmar");
    private final By botonVolver = By.id("btnVolver");
    private final By mensaje = By.id("mensaje");
    private final By codigoVenta = By.id("codigoVenta");
    private final By mensajeError = By.id("errorCompra");

    public CompraPagina(WebDriver driver) {
        super(driver);
    }

    // 2. ACCIONES
    public CompraPagina elegirCantidad(int unidades) {
        esperarProducto();
        new Select(driver.findElement(listaCantidad)).selectByValue(String.valueOf(unidades));
        pausa();
        return this;
    }

    public CompraPagina confirmar() {
        hacerClic(botonConfirmar);
        return this;
    }

    public CatalogoPagina volverAlCatalogo() {
        hacerClic(botonVolver);
        return new CatalogoPagina(driver);
    }

    // El nombre del producto cambia de "Cargando..." al nombre real cuando llegan los datos
    private void esperarProducto() {
        espera.until(ExpectedConditions.not(
                ExpectedConditions.textToBe(producto, "Cargando...")));
    }

    // 3. LECTURAS
    public String leerProducto() {
        esperarProducto();
        return leerTexto(producto);
    }

    // El total se recalcula con la API después de elegir la cantidad: se espera a que llegue
    public boolean totalEs(String esperado) {
        try {
            return espera.until(ExpectedConditions.textToBe(total, esperado));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String leerSubtotal() {
        return leerTexto(subtotal);
    }

    public String leerDescuento() {
        return leerTexto(descuento);
    }

    public String leerIgv() {
        return leerTexto(igv);
    }

    public String leerTotal() {
        return leerTexto(total);
    }

    public String leerMensaje() {
        return leerTexto(mensaje);
    }

    public String leerError() {
        return leerTexto(mensajeError);
    }

    // "Código de venta: 2"  ->  2   (es el id con que se guardó en la tabla ventas)
    public int leerCodigo() {
        String texto = leerTexto(codigoVenta);
        return Integer.parseInt(texto.substring(texto.indexOf(':') + 1).trim());
    }

    public boolean confirmarEstaHabilitado() {
        return espera.until(ExpectedConditions.visibilityOfElementLocated(botonConfirmar)).isEnabled();
    }

    public List<String> leerOpcionesDeCantidad() {
        esperarProducto();
        List<String> textos = new ArrayList<>();
        for (WebElement opcion : new Select(driver.findElement(listaCantidad)).getOptions()) {
            textos.add(opcion.getText());
        }
        return textos;
    }

    public String leerCantidadElegida() {
        return new Select(driver.findElement(listaCantidad)).getFirstSelectedOption().getText();
    }
}
