package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CatalogoPagina;
import pages.LoginPagina;

import java.sql.SQLException;

// Sesiones 14 y 15: los datos de prueba se leen DE LA BASE DE DATOS (DataProvider)
public class LoginBDTest extends PruebaBase {

    @DataProvider(name = "clientesActivos")
    public Object[][] clientesActivos() throws SQLException {
        return ConsultasBD.clientes(false);       // {usuario, clave, nombre}
    }

    @DataProvider(name = "clientesBloqueados")
    public Object[][] clientesBloqueados() throws SQLException {
        return ConsultasBD.clientes(true);
    }

    @Test(dataProvider = "clientesActivos", groups = {"humo", "regresion"},
            description = "Cada cliente activo de la BD puede ingresar")
    public void clienteActivoIngresa(String usuario, String clave, String nombre) {
        CatalogoPagina catalogo = new LoginPagina(driver).abrir().iniciarSesion(usuario, clave);
        Assert.assertEquals(catalogo.leerBienvenida(), "Bienvenido(a), " + nombre);
    }

    @Test(dataProvider = "clientesBloqueados", groups = {"regresion"},
            description = "Cada cliente bloqueado de la BD es rechazado")
    public void clienteBloqueadoNoIngresa(String usuario, String clave, String nombre) {
        LoginPagina login = new LoginPagina(driver).abrir();
        login.intentarIniciarSesion(usuario, clave);
        Assert.assertEquals(login.leerError(), "Usuario bloqueado");
    }

    @Test(groups = {"regresion"}, description = "Una clave incorrecta muestra el error")
    public void claveIncorrecta() {
        LoginPagina login = new LoginPagina(driver).abrir();
        login.intentarIniciarSesion("carla", "clave-mala");
        Assert.assertEquals(login.leerError(), "Usuario o clave incorrectos");
    }
}
