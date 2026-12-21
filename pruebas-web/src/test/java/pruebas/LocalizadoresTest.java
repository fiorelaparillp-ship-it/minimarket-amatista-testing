package pruebas;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.CatalogoPagina;
import pages.CompraPagina;
import pages.LoginPagina;

import java.util.List;

import static org.openqa.selenium.support.locators.RelativeLocator.with;

// Sesiones 8, 9 y 10: localizadores tradicionales, relativos y listas desplegables (Select)
public class LocalizadoresTest extends PruebaBase {

    @Test(groups = {"regresion"},
            description = "Localizadores tradicionales: id, css, xpath y texto del enlace")
    public void localizadoresTradicionales() {
        new LoginPagina(driver).abrir();
        SoftAssert suave = new SoftAssert();

        WebElement porId = driver.findElement(By.id("usuario"));
        suave.assertEquals(porId.getAttribute("placeholder"), "Ejemplo: carla", "por id");

        WebElement porCss = driver.findElement(By.cssSelector("input[type='password']"));
        suave.assertEquals(porCss.getAttribute("id"), "clave", "por css");

        WebElement porXpath = driver.findElement(By.xpath("//button[text()='Ingresar']"));
        suave.assertEquals(porXpath.getAttribute("id"), "btnIngresar", "por xpath");

        WebElement porTexto = driver.findElement(By.linkText("Crear una cuenta"));
        suave.assertEquals(porTexto.getAttribute("id"), "enlaceRegistro", "por linkText");

        WebElement porParcial = driver.findElement(By.partialLinkText("Crear"));
        suave.assertEquals(porParcial.getAttribute("id"), "enlaceRegistro", "por partialLinkText");

        WebElement porClase = driver.findElement(By.className("logo"));
        suave.assertEquals(porClase.getAttribute("alt"), "MiniMarket Amatista", "por className");

        suave.assertAll();
    }

    @Test(groups = {"regresion"}, description = "Localizadores relativos: above y below")
    public void localizadoresRelativos() {
        new LoginPagina(driver).abrir();
        SoftAssert suave = new SoftAssert();

        // el <input> que está DEBAJO del campo usuario es la clave
        WebElement debajo = driver.findElement(with(By.tagName("input")).below(By.id("usuario")));
        suave.assertEquals(debajo.getAttribute("id"), "clave", "input debajo de usuario");

        // el <input> que está ENCIMA de la clave es el usuario
        WebElement encima = driver.findElement(with(By.tagName("input")).above(By.id("clave")));
        suave.assertEquals(encima.getAttribute("id"), "usuario", "input encima de clave");

        // la etiqueta más cercana por encima de la clave dice "Clave"
        WebElement etiqueta = driver.findElement(with(By.tagName("label")).above(By.id("clave")));
        suave.assertEquals(etiqueta.getText(), "Clave", "label encima de clave");

        // el botón que está debajo de la clave es Ingresar
        WebElement boton = driver.findElement(with(By.tagName("button")).below(By.id("clave")));
        suave.assertEquals(boton.getAttribute("id"), "btnIngresar", "botón debajo de clave");

        suave.assertAll();
    }

    @Test(groups = {"regresion"},
            description = "Listas desplegables (Select): categoría del catálogo y cantidad de la compra")
    public void listasDesplegables() {
        CatalogoPagina catalogo = new LoginPagina(driver).abrir().iniciarSesion("carla", "1234");
        catalogo.contarProductos();

        // Lista 1: categorías del catálogo
        Assert.assertEquals(catalogo.leerCategorias(),
                List.of("Todas las categorías", "Abarrotes", "Bebidas", "Lácteos", "Limpieza", "Snacks"));
        catalogo.elegirCategoria("Bebidas");
        Assert.assertEquals(catalogo.leerResultado(), "2 productos encontrados");

        // Lista 2: cantidad de la compra (no se confirma, así que no cambia la base de datos)
        CompraPagina compra = catalogo.agregar("Gaseosa cola 1.5 L");
        Assert.assertEquals(compra.leerOpcionesDeCantidad(), List.of("1 unidad", "2 unidades",
                "3 unidades", "5 unidades", "10 unidades", "12 unidades"));
        Assert.assertEquals(compra.leerCantidadElegida(), "1 unidad", "por defecto debe estar 1");
        compra.elegirCantidad(5);
        Assert.assertEquals(compra.leerCantidadElegida(), "5 unidades");
    }
}
