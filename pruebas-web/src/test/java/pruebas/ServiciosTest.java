package pruebas;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.ServiciosPagina;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ServiciosTest extends PruebaBase {

    private ServiciosPagina pagina() { return new ServiciosPagina(driver).abrir(); }

    @Test(priority = 1, groups = {"regresion"}, description = "Radios, checkbox, lista múltiple y foto")
    public void formularioDePedido() throws IOException {
        Path foto = Files.createTempFile("foto", ".png");
        ServiciosPagina p = pagina();
        p.clic("yape");
        p.clic("bolsa");
        p.elegirExtras("Boleta", "Delivery");
        p.subirFoto(foto.toAbsolutePath().toString());
        p.clic("btnPedido");
        Assert.assertTrue(p.marcado("yape"));
        Assert.assertEquals(p.resumen(), "Yape | con bolsa | Boleta+Delivery | con foto");
    }

    @Test(priority = 2, groups = {"regresion"}, description = "alert, confirm y prompt")
    public void alertas() {
        ServiciosPagina p = pagina();
        p.alerta("btnAlerta").accept();
        Assert.assertEquals(p.resultado(), "Alerta cerrada");
        p.alerta("btnConfirmar").dismiss();
        Assert.assertEquals(p.resultado(), "Cancelado");
        var cupon = p.alerta("btnPrompt");
        cupon.sendKeys("AMATISTA");
        cupon.accept();
        Assert.assertEquals(p.resultado(), "Cupón: AMATISTA");
    }

    @Test(dependsOnMethods = "alertas", groups = {"regresion"}, description = "Ventana, pestaña y frame")
    public void ventanasYFrame() {
        ServiciosPagina p = pagina();
        Assert.assertEquals(p.tituloDeVentanaNueva("btnVentana"), "Ayuda - MiniMarket");
        Assert.assertEquals(p.tituloDeVentanaNueva("enlace"), "Ayuda - MiniMarket");
        Assert.assertEquals(p.buscarEnFrame("arroz"), "Resultados para: arroz");
    }

    @Test(groups = {"regresion"}, description = "Hover, doble clic, clic derecho, arrastrar y captcha")
    public void ratonYCaptcha() {
        ServiciosPagina p = pagina();
        p.elegirHorarios();
        Assert.assertEquals(p.resultado(), "Horarios");
        p.dobleClic();
        Assert.assertEquals(p.resultado(), "Doble clic detectado");
        p.devolverProducto();
        Assert.assertEquals(p.resultado(), "Producto devuelto");
        p.arrastrarAlCarrito();
        Assert.assertEquals(p.resultado(), "Agregado: Arroz");
        p.resolverCaptcha();
        Assert.assertEquals(p.resultado(), "Captcha correcto");
    }

    @Test(groups = {"regresion"}, description = "toRightOf, toLeftOf, near y ancestor")
    public void localizadores() {
        ServiciosPagina p = pagina();
        Assert.assertEquals(p.botonDerechaDe("btnPedido"), "Limpiar");
        Assert.assertEquals(p.botonIzquierdaDe("btnLimpiar"), "Registrar pedido");
        Assert.assertEquals(p.etiquetaCercaDe("bolsa"), "Bolsa");
        Assert.assertEquals(p.seccionDe("yape"), "Pago y entrega");
    }

    @DataProvider(name = "errores")
    public Object[][] errores() {
        return new Object[][] {
                {"tapado", "ElementClickInterceptedException"},
                {"viejo", "StaleElementReferenceException"},
                {"alerta", "NoAlertPresentException"},
                {"frame", "NoSuchFrameException"},
                {"xpath", "InvalidSelectorException"}
        };
    }

    @Test(dataProvider = "errores", groups = {"regresion"}, description = "Excepciones de Selenium")
    public void excepciones(String caso, String esperada) {
        ServiciosPagina p = pagina();
        String obtenida = switch (caso) {
            case "tapado" -> p.clicTapado();
            case "viejo" -> p.elementoViejo();
            case "alerta" -> p.sinAlerta();
            case "frame" -> p.frameInexistente();
            default -> p.xpathMalEscrito();
        };
        Assert.assertEquals(obtenida, esperada);
    }

    @Test(enabled = false, description = "Pendiente: pago con tarjeta")
    public void pagoConTarjeta() { }
}
