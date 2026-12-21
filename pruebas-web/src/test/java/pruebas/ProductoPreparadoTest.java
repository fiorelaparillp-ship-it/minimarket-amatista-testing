package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CatalogoPagina;
import pages.LoginPagina;

import java.sql.SQLException;

// Sesión 15: PREPARAR los datos desde la BD antes de la prueba, y BORRARLOS al terminar
//   1. Preparar (INSERT)  2. Actuar (pantalla)  3. Verificar  4. Limpiar (DELETE)
public class ProductoPreparadoTest extends PruebaBase {

    private static final String NOMBRE = "Producto de prueba automatizada";

    @BeforeMethod(alwaysRun = true)
    public void prepararDatos() throws SQLException {
        ConsultasBD.borrarProducto(NOMBRE);
        ConsultasBD.insertarProducto(NOMBRE, "Snacks", "2.00", 8);
    }

    @Test(groups = {"regresion"}, description = "Un producto insertado en la BD aparece en pantalla")
    public void productoNuevoApareceEnElCatalogo() {
        CatalogoPagina catalogo = new LoginPagina(driver).abrir().iniciarSesion("elena", "e2026");
        catalogo.contarProductos();
        catalogo.buscar("prueba automatizada");

        Assert.assertEquals(catalogo.leerResultado(), "1 producto encontrado");
        Assert.assertEquals(catalogo.leerEstado(NOMBRE), "Disponible");
        Assert.assertEquals(catalogo.leerPrecio(NOMBRE), "S/ 2.00");
    }

    @AfterMethod(alwaysRun = true)
    public void limpiarDatos() throws SQLException {
        ConsultasBD.borrarProducto(NOMBRE);
    }
}
