package pe.edu.iestp.minimarket.repositorio;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.iestp.minimarket.modelo.Cliente;

import java.util.Optional;

@Repository
public class ClienteJdbc implements ClienteRepositorio {

    private final JdbcTemplate jdbc;

    public ClienteJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Cliente> buscarPorUsuario(String usuario) {
        String sql = "SELECT id, usuario, clave, nombre, bloqueado FROM clientes WHERE usuario = ?";
        return jdbc.query(sql, (rs, fila) -> new Cliente(
                rs.getLong("id"),
                rs.getString("usuario"),
                rs.getString("clave"),
                rs.getString("nombre"),
                rs.getBoolean("bloqueado")), usuario).stream().findFirst();
    }

    @Override
    public void crear(String usuario, String clave, String nombre) {
        jdbc.update("INSERT INTO clientes (usuario, clave, nombre) VALUES (?, ?, ?)",
                usuario, clave, nombre);
    }
}
