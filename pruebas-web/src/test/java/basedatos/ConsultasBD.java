package basedatos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Todas las consultas que usan las pruebas, en un solo lugar
// (es la misma idea de POM, pero para la base de datos)
public class ConsultasBD {

    // ---------- CONSULTAS (SELECT): leer para verificar ----------

    public static int contarProductos() throws SQLException {
        return contar("SELECT COUNT(*) FROM productos");
    }

    public static int contarClientes() throws SQLException {
        return contar("SELECT COUNT(*) FROM clientes");
    }

    public static int contarVentas() throws SQLException {
        return contar("SELECT COUNT(*) FROM ventas");
    }

    // Cuántos productos tienen ese texto en el nombre (como hace el buscador del catálogo)
    public static int contarProductosCon(String texto) throws SQLException {
        String sql = "SELECT COUNT(*) FROM productos WHERE nombre LIKE ?";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int stockDe(String nombreProducto) throws SQLException {
        String sql = "SELECT stock FROM productos WHERE nombre = ?";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreProducto);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("stock");
            }
        }
    }

    public static List<String> nombresDeProductos() throws SQLException {
        String sql = "SELECT nombre FROM productos ORDER BY id";
        List<String> nombres = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                nombres.add(rs.getString("nombre"));
            }
        }
        return nombres;
    }

    // Devuelve el nombre del cliente, o null si no existe
    public static String nombreDeCliente(String usuario) throws SQLException {
        String sql = "SELECT nombre FROM clientes WHERE usuario = ?";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("nombre") : null;
            }
        }
    }

    // Quién compró qué, en una sola línea: "carla | Arroz extra 1 kg | 2"
    public static String datosDeLaVenta(int codigo) throws SQLException {
        String sql = "SELECT c.usuario, p.nombre, v.cantidad FROM ventas v "
                + "JOIN clientes c ON c.id = v.cliente_id "
                + "JOIN productos p ON p.id = v.producto_id WHERE v.id = ?";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getString("usuario") + " | " + rs.getString("nombre")
                        + " | " + rs.getInt("cantidad");
            }
        }
    }

    // Los montos de la venta: "subtotal | descuento | igv | total"  (ej.: "9.00 | 0.00 | 1.62 | 10.62")
    public static String totalesDeLaVenta(int codigo) throws SQLException {
        String sql = "SELECT subtotal, descuento, igv, total FROM ventas WHERE id = ?";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getBigDecimal("subtotal").toPlainString()
                        + " | " + rs.getBigDecimal("descuento").toPlainString()
                        + " | " + rs.getBigDecimal("igv").toPlainString()
                        + " | " + rs.getBigDecimal("total").toPlainString();
            }
        }
    }

    // Filas {usuario, clave, nombre} para un DataProvider
    public static Object[][] clientes(boolean bloqueados) throws SQLException {
        String sql = "SELECT usuario, clave, nombre FROM clientes WHERE bloqueado = ? ORDER BY id";
        List<Object[]> filas = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, bloqueados);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[] {rs.getString("usuario"),
                            rs.getString("clave"), rs.getString("nombre")});
                }
            }
        }
        return filas.toArray(new Object[0][]);
    }

    private static int contar(String sql) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // ---------- CAMBIOS (INSERT, UPDATE, DELETE): preparar y limpiar ----------

    public static void insertarProducto(String nombre, String categoria, String precio, int stock)
            throws SQLException {
        ejecutar("INSERT INTO productos (nombre, categoria, precio, stock) VALUES (?, ?, ?, ?)",
                nombre, categoria, new BigDecimal(precio), stock);
    }

    public static void borrarProducto(String nombre) throws SQLException {
        ejecutar("DELETE FROM productos WHERE nombre = ?", nombre);
    }

    public static void fijarStock(String nombre, int stock) throws SQLException {
        ejecutar("UPDATE productos SET stock = ? WHERE nombre = ?", stock, nombre);
    }

    public static void insertarCliente(String usuario, String clave, String nombre)
            throws SQLException {
        ejecutar("INSERT INTO clientes (usuario, clave, nombre) VALUES (?, ?, ?)",
                usuario, clave, nombre);
    }

    // Hay que borrar las ventas ANTES de borrar al cliente (la venta apunta al cliente)
    public static void borrarVentasDeCliente(String usuario) throws SQLException {
        ejecutar("DELETE FROM ventas WHERE cliente_id = (SELECT id FROM clientes WHERE usuario = ?)",
                usuario);
    }

    public static void borrarCliente(String usuario) throws SQLException {
        ejecutar("DELETE FROM clientes WHERE usuario = ?", usuario);
    }

    // Ejecuta un INSERT, UPDATE o DELETE con sus valores en orden
    private static void ejecutar(String sql, Object... valores) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }
            ps.executeUpdate();
        }
    }
}
