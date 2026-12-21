package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CatalogoPagina;
import pages.CompraPagina;
import pages.LoginPagina;
import utilidades.Capturas;

import java.sql.SQLException;

// PRUEBA INTEGRADORA: junta Selenium + Page Objects + TestNG + JDBC (Sesiones 7 a 15)
//   Preparar (BD) -> Actuar (pantalla) -> Verificar (pantalla y BD) -> Limpiar (BD)
public class FlujoCompletoTest extends PruebaBase {

    private static final String USUARIO = "prueba_flujo";
    private static final String CLAVE = "flujo123";
    private static final String NOMBRE = "Cliente Flujo";
    private static final String PRODUCTO = "Leche evaporada 400 g";

    private int stockInicial;

    // 1. PREPARAR: el cliente se crea directo en la base de datos (rápido)
    @BeforeMethod(alwaysRun = true)
    public void prepararDatos() throws SQLException {
        stockInicial = ConsultasBD.stockDe(PRODUCTO);
        ConsultasBD.borrarVentasDeCliente(USUARIO);
        ConsultasBD.borrarCliente(USUARIO);
        ConsultasBD.insertarCliente(USUARIO, CLAVE, NOMBRE);
    }

    @Test(groups = {"regresion"},
            description = "Flujo completo: ingresar, buscar, comprar, verificar en BD y salir")
    public void flujoCompleto() throws SQLException {
        // 2. ACTUAR en la pantalla
        CatalogoPagina catalogo = new LoginPagina(driver).abrir().iniciarSesion(USUARIO, CLAVE);
        Assert.assertEquals(catalogo.leerBienvenida(), "Bienvenido(a), " + NOMBRE);
        Capturas.paso(driver, "FlujoCompleto.paso1-catalogo");

        // la búsqueda en pantalla debe coincidir con la BD
        catalogo.contarProductos();
        catalogo.buscar("leche");
        int enBaseDatos = ConsultasBD.contarProductosCon("leche");
        String esperado = enBaseDatos == 1 ? "1 producto encontrado" : enBaseDatos + " productos encontrados";
        Assert.assertEquals(catalogo.leerResultado(), esperado);
        Capturas.paso(driver, "FlujoCompleto.paso2-busqueda");

        CompraPagina compra = catalogo.agregar(PRODUCTO);
        compra.elegirCantidad(5);
        Assert.assertTrue(compra.totalEs("S/ 23.54"), "5 x S/ 4.20 con 5 % de descuento e IGV");
        compra.confirmar();
        Assert.assertEquals(compra.leerMensaje(),
                "Compra registrada: 5 x Leche evaporada 400 g por S/ 23.54");
        Capturas.paso(driver, "FlujoCompleto.paso3-compra-confirmada");

        // 3. VERIFICAR en la base de datos
        int codigo = compra.leerCodigo();
        Assert.assertEquals(ConsultasBD.datosDeLaVenta(codigo), USUARIO + " | " + PRODUCTO + " | 5");
        Assert.assertEquals(ConsultasBD.totalesDeLaVenta(codigo), "21.00 | 1.05 | 3.59 | 23.54");
        Assert.assertEquals(ConsultasBD.stockDe(PRODUCTO), stockInicial - 5);

        // ...y en el catálogo
        catalogo = compra.volverAlCatalogo();
        Assert.assertEquals(catalogo.leerEstado(PRODUCTO), "Disponible");
        Capturas.paso(driver, "FlujoCompleto.paso4-catalogo-actualizado");

        // cerrar sesión
        LoginPagina login = catalogo.cerrarSesion();
        Assert.assertEquals(login.leerTitulo(), "Iniciar sesión");
    }

    // 4. LIMPIAR: la BD queda como al inicio, aunque la prueba falle
    @AfterMethod(alwaysRun = true)
    public void limpiarDatos() throws SQLException {
        ConsultasBD.borrarVentasDeCliente(USUARIO);
        ConsultasBD.fijarStock(PRODUCTO, stockInicial);
        ConsultasBD.borrarCliente(USUARIO);
    }
}
