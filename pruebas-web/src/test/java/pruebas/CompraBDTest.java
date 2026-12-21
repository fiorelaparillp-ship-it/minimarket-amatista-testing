package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CatalogoPagina;
import pages.CompraPagina;
import pages.LoginPagina;

import java.sql.SQLException;

// Sesión 15: la pantalla dice "Compra registrada"... ¿de verdad se guardó en la BD?
// Una compra cambia DOS tablas: inserta en "ventas" y baja el "stock" del producto.
public class CompraBDTest extends PruebaBase {

    private static final String ARROZ = "Arroz extra 1 kg";
    private static final String AGUA = "Agua mineral 625 ml";
    private static final String DETERGENTE = "Detergente en polvo 500 g";

    private int stockArroz;
    private int stockAgua;
    private int stockDetergente;

    // Guardamos el stock inicial para dejarlo igual al terminar
    @BeforeMethod(alwaysRun = true)
    public void guardarStockInicial() throws SQLException {
        stockArroz = ConsultasBD.stockDe(ARROZ);
        stockAgua = ConsultasBD.stockDe(AGUA);
        stockDetergente = ConsultasBD.stockDe(DETERGENTE);
    }

    private CompraPagina entrarYElegir(String producto) {
        return new LoginPagina(driver).abrir()
                .iniciarSesion("carla", "1234")
                .agregar(producto);
    }

    @Test(groups = {"humo", "regresion"},
            description = "La compra hecha en pantalla queda guardada en la BD")
    public void compraSeGuardaEnLaBD() throws SQLException {
        CompraPagina compra = entrarYElegir(ARROZ);
        compra.elegirCantidad(2);
        Assert.assertTrue(compra.totalEs("S/ 10.62"), "El total debe ser S/ 10.62");
        compra.confirmar();
        Assert.assertEquals(compra.leerMensaje(), "Compra registrada: 2 x Arroz extra 1 kg por S/ 10.62");

        int codigo = compra.leerCodigo();
        Assert.assertEquals(ConsultasBD.datosDeLaVenta(codigo), "carla | Arroz extra 1 kg | 2");
        Assert.assertEquals(ConsultasBD.totalesDeLaVenta(codigo), "9.00 | 0.00 | 1.62 | 10.62");
        Assert.assertEquals(ConsultasBD.stockDe(ARROZ), stockArroz - 2, "El stock debe bajar 2");
    }

    @Test(groups = {"regresion"},
            description = "10 unidades llevan 10 % de descuento y se guarda en la BD")
    public void compraConDescuento() throws SQLException {
        CompraPagina compra = entrarYElegir(AGUA);
        compra.elegirCantidad(10);
        Assert.assertTrue(compra.totalEs("S/ 15.93"), "El total debe ser S/ 15.93");
        Assert.assertEquals(compra.leerDescuento(), "S/ 1.50");
        compra.confirmar();
        Assert.assertEquals(compra.leerMensaje(), "Compra registrada: 10 x Agua mineral 625 ml por S/ 15.93");

        int codigo = compra.leerCodigo();
        Assert.assertEquals(ConsultasBD.totalesDeLaVenta(codigo), "15.00 | 1.50 | 2.43 | 15.93");
        Assert.assertEquals(ConsultasBD.stockDe(AGUA), stockAgua - 10);
    }

    @Test(groups = {"regresion"},
            description = "Más de 10 unidades da error y la BD no cambia")
    public void cantidadNoPermitida() throws SQLException {
        int ventasAntes = ConsultasBD.contarVentas();

        CompraPagina compra = entrarYElegir(AGUA);
        compra.elegirCantidad(12);
        compra.confirmar();

        Assert.assertEquals(compra.leerError(), "No se puede comprar más de 10 unidades");
        Assert.assertTrue(compra.confirmarEstaHabilitado(), "El botón sigue activo tras el error");
        Assert.assertEquals(ConsultasBD.contarVentas(), ventasAntes, "No debe guardarse ninguna venta");
        Assert.assertEquals(ConsultasBD.stockDe(AGUA), stockAgua, "El stock no debe cambiar");
    }

    @Test(groups = {"regresion"},
            description = "Si la compra agota el producto, el catálogo lo muestra Agotado")
    public void compraQueAgotaElProducto() throws SQLException {
        CompraPagina compra = entrarYElegir(DETERGENTE);   // el detergente tiene stock 3
        compra.elegirCantidad(3);
        compra.confirmar();
        Assert.assertEquals(compra.leerMensaje(), "Compra registrada: 3 x " + DETERGENTE + " por S/ 24.07");
        Assert.assertEquals(ConsultasBD.stockDe(DETERGENTE), 0);

        CatalogoPagina catalogo = compra.volverAlCatalogo();
        Assert.assertEquals(catalogo.leerEstado(DETERGENTE), "Agotado");
        Assert.assertFalse(catalogo.sePuedeAgregar(DETERGENTE), "El botón debe estar deshabilitado");
    }

    // LIMPIEZA: dejar la BD como estaba, para que las pruebas se puedan repetir
    @AfterMethod(alwaysRun = true)
    public void limpiarDatos() throws SQLException {
        ConsultasBD.borrarVentasDeCliente("carla");        // carla no tiene ventas al inicio
        ConsultasBD.fijarStock(ARROZ, stockArroz);
        ConsultasBD.fijarStock(AGUA, stockAgua);
        ConsultasBD.fijarStock(DETERGENTE, stockDetergente);
    }
}
