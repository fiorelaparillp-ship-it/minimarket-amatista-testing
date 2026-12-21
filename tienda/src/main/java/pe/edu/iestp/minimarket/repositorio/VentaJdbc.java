package pe.edu.iestp.minimarket.repositorio;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.iestp.minimarket.modelo.Cotizacion;

import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class VentaJdbc implements VentaRepositorio {

    private final JdbcTemplate jdbc;

    public VentaJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long registrar(long clienteId, long productoId, int cantidad, Cotizacion c) {
        String sql = "INSERT INTO ventas (cliente_id, producto_id, cantidad, subtotal, descuento, igv, total) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder llave = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, clienteId);
            ps.setLong(2, productoId);
            ps.setInt(3, cantidad);
            ps.setBigDecimal(4, c.subtotal());
            ps.setBigDecimal(5, c.descuento());
            ps.setBigDecimal(6, c.igv());
            ps.setBigDecimal(7, c.total());
            return ps;
        }, llave);
        return llave.getKey().longValue();
    }
}
