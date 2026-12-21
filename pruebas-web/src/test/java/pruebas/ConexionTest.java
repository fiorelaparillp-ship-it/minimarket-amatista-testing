package pruebas;

import basedatos.BaseDatos;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Sesión 15: primeros pasos con JDBC. Solo base de datos, sin abrir el navegador.
public class ConexionTest {

    @Test(groups = {"humo", "regresion"}, description = "Conectarse a la base de datos")
    public void conectar() throws SQLException {
        Connection con = BaseDatos.conectar();
        Assert.assertTrue(con.isValid(2), "La conexión debe estar activa");
        con.close();
    }

    @Test(groups = {"regresion"}, description = "Contar los productos con SELECT COUNT (los 5 pasos de JDBC)")
    public void contarProductos() throws SQLException {
        Connection con = BaseDatos.conectar();                                    // 1. conectar
        PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM productos"); // 2. preparar
        ResultSet rs = ps.executeQuery();                                         // 3. ejecutar
        rs.next();                                                                // 4. leer
        int cantidad = rs.getInt(1);
        con.close();                                                              // 5. cerrar

        Assert.assertEquals(cantidad, 11);
    }

    @Test(groups = {"regresion"}, description = "Buscar un cliente con un parámetro (?)")
    public void buscarCliente() throws SQLException {
        String sql = "SELECT nombre, bloqueado FROM clientes WHERE usuario = ?";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "carla");                 // el ? se reemplaza por "carla"
            try (ResultSet rs = ps.executeQuery()) {
                Assert.assertTrue(rs.next(), "Debe existir el cliente carla");
                Assert.assertEquals(rs.getString("nombre"), "Carla Mamani");
                Assert.assertFalse(rs.getBoolean("bloqueado"));
            }
        }
    }
}
