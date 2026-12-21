package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import pages.CatalogoPagina;
import pages.LoginPagina;
import pages.RegistroPagina;

import java.sql.SQLException;

// Sesión 15: crear una cuenta en pantalla debe crear el cliente en la BD
public class RegistroBDTest extends PruebaBase {

    // Un usuario que se nota que es de prueba
    private static final String USUARIO = "prueba_auto";

    @Test(groups = {"regresion"}, description = "El registro crea el cliente en la BD")
    public void registroCreaCliente() throws SQLException {
        Assert.assertNull(ConsultasBD.nombreDeCliente(USUARIO), "Aún no debe existir");

        RegistroPagina registro = new RegistroPagina(driver).abrir()
                .registrar("Usuario De Prueba", USUARIO, "clave123");
        Assert.assertEquals(registro.leerMensaje(), "Cuenta creada para prueba_auto");

        Assert.assertEquals(ConsultasBD.nombreDeCliente(USUARIO), "Usuario De Prueba");
    }

    @Test(groups = {"regresion"}, description = "La cuenta nueva puede iniciar sesión")
    public void cuentaNuevaIngresa() {
        RegistroPagina registro = new RegistroPagina(driver).abrir()
                .registrar("Usuario De Prueba", USUARIO, "clave123");
        registro.leerMensaje();                    // espera a que la cuenta esté creada

        CatalogoPagina catalogo = new LoginPagina(driver).abrir().iniciarSesion(USUARIO, "clave123");
        Assert.assertEquals(catalogo.leerBienvenida(), "Bienvenido(a), Usuario De Prueba");
    }

    @Test(groups = {"regresion"}, description = "No se puede repetir un usuario")
    public void usuarioRepetido() throws SQLException {
        RegistroPagina registro = new RegistroPagina(driver).abrir()
                .registrar("Otra Carla", "carla", "9999");
        Assert.assertEquals(registro.leerError(), "El usuario ya existe");
        Assert.assertEquals(ConsultasBD.nombreDeCliente("carla"), "Carla Mamani",
                "La cuenta original no debe cambiar");
    }

    @AfterMethod(alwaysRun = true)
    public void limpiarDatos() throws SQLException {
        ConsultasBD.borrarCliente(USUARIO);
    }
}
