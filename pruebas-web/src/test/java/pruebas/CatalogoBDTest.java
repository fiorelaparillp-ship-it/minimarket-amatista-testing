package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.CatalogoPagina;
import pages.LoginPagina;

import java.sql.SQLException;

// Sesión 15: lo que muestra la pantalla debe coincidir con lo que hay en la base de datos
public class CatalogoBDTest extends PruebaBase {

    private CatalogoPagina entrar() {
        return new LoginPagina(driver).abrir().iniciarSesion("carla", "1234");
    }

    // La regla del estado, escrita aparte para comparar (caja negra: no usamos el código de la tienda)
    private String estadoEsperado(int stock) {
        if (stock <= 0) {
            return "Agotado";
        }
        return stock <= 5 ? "Stock bajo" : "Disponible";
    }

    @Test(groups = {"humo", "regresion"},
            description = "La cantidad de productos en pantalla es la de la BD")
    public void cantidadDeProductos() throws SQLException {
        int enPantalla = entrar().contarProductos();
        int enBaseDatos = ConsultasBD.contarProductos();
        Assert.assertEquals(enPantalla, enBaseDatos);
    }

    @Test(groups = {"regresion"},
            description = "El estado de cada producto en pantalla corresponde al stock de la BD")
    public void estadoDeCadaProducto() throws SQLException {
        CatalogoPagina catalogo = entrar();
        catalogo.contarProductos();           // espera a que se carguen las tarjetas
        SoftAssert suave = new SoftAssert();
        for (String nombre : ConsultasBD.nombresDeProductos()) {
            String esperado = estadoEsperado(ConsultasBD.stockDe(nombre));
            suave.assertEquals(catalogo.leerEstado(nombre), esperado, nombre);
        }
        suave.assertAll();
    }
}
