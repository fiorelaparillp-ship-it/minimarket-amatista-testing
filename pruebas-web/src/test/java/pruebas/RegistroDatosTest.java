package pruebas;

import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.RegistroPagina;

import java.sql.SQLException;

// Sesiones 14 y 15: pruebas del registro con DataProvider, verificando PANTALLA y BASE DE DATOS
public class RegistroDatosTest extends PruebaBase {

    // Clientes de prueba que esta clase puede crear. Se borran SIEMPRE al terminar.
    // (aquí no está "carla": un cliente real nunca se borra)
    private static final String[] USUARIOS_DE_PRUEBA = {
            "prueba_auto1", "prueba_auto2", "prueba_auto3", "prueba_auto4"
    };

    @DataProvider(name = "registrosValidos")
    public Object[][] registrosValidos() {
        return new Object[][] {
                // {nombre, usuario, clave}
                {"Lucia Torres", "prueba_auto1", "l12345"},
                {"Jorge Vilca", "prueba_auto2", "j67890"}
        };
    }

    @DataProvider(name = "registrosInvalidos")
    public Object[][] registrosInvalidos() {
        return new Object[][] {
                // {nombre, usuario, clave, error esperado}
                {"",            "prueba_auto3", "clave123", "Complete todos los campos"},
                {"Sin Usuario", "",             "clave123", "Complete todos los campos"},
                {"Sin Clave",   "prueba_auto4", "",         "Complete todos los campos"},
                {"Otra Carla",  "carla",        "9999",     "El usuario ya existe"}
        };
    }

    @Test(dataProvider = "registrosValidos", groups = {"humo", "regresion"},
            description = "Un registro válido muestra el mensaje y crea el cliente en la BD")
    public void registroValido(String nombre, String usuario, String clave) throws SQLException {
        Assert.assertNull(ConsultasBD.nombreDeCliente(usuario), "Antes de registrar, no debe existir");

        RegistroPagina registro = new RegistroPagina(driver).abrir().registrar(nombre, usuario, clave);

        Assert.assertEquals(registro.leerMensaje(), "Cuenta creada para " + usuario);   // pantalla
        Assert.assertEquals(ConsultasBD.nombreDeCliente(usuario), nombre,                // base de datos
                "El cliente debe quedar guardado con ese nombre");
    }

    @Test(dataProvider = "registrosInvalidos", groups = {"regresion"},
            description = "Un registro inválido muestra el error y NO cambia la BD")
    public void registroInvalido(String nombre, String usuario, String clave, String errorEsperado)
            throws SQLException {
        int clientesAntes = ConsultasBD.contarClientes();
        String nombreAntes = ConsultasBD.nombreDeCliente(usuario);      // null si no existe

        RegistroPagina registro = new RegistroPagina(driver).abrir().registrar(nombre, usuario, clave);

        Assert.assertEquals(registro.leerError(), errorEsperado);                         // pantalla
        Assert.assertEquals(ConsultasBD.contarClientes(), clientesAntes,                  // base de datos
                "No debe haberse creado ningún cliente");
        Assert.assertEquals(ConsultasBD.nombreDeCliente(usuario), nombreAntes,
                "El cliente existente no debe cambiar");
    }

    @AfterMethod(alwaysRun = true)
    public void limpiarDatos() throws SQLException {
        for (String usuario : USUARIOS_DE_PRUEBA) {
            ConsultasBD.borrarCliente(usuario);
        }
    }
}
