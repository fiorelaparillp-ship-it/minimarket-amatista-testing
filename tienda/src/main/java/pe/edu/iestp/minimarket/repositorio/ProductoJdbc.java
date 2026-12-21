package pe.edu.iestp.minimarket.repositorio;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pe.edu.iestp.minimarket.modelo.Producto;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductoJdbc implements ProductoRepositorio {

    private static final RowMapper<Producto> FILA = (rs, n) -> new Producto(
            rs.getLong("id"),
            rs.getString("nombre"),
            rs.getString("categoria"),
            rs.getBigDecimal("precio"),
            rs.getInt("stock"));

    private final JdbcTemplate jdbc;

    public ProductoJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Producto> listar(String texto, String categoria) {
        String sql = "SELECT id, nombre, categoria, precio, stock FROM productos "
                + "WHERE (? = '' OR nombre LIKE ?) AND (? = '' OR categoria = ?) ORDER BY id";
        return jdbc.query(sql, FILA, texto, "%" + texto + "%", categoria, categoria);
    }

    @Override
    public Optional<Producto> buscarPorId(long id) {
        String sql = "SELECT id, nombre, categoria, precio, stock FROM productos WHERE id = ?";
        return jdbc.query(sql, FILA, id).stream().findFirst();
    }

    @Override
    public boolean descontarStock(long id, int cantidad) {
        // "AND stock >= ?" evita que el stock quede negativo aunque dos clientes compren a la vez
        int filas = jdbc.update("UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?",
                cantidad, id, cantidad);
        return filas == 1;
    }
}
