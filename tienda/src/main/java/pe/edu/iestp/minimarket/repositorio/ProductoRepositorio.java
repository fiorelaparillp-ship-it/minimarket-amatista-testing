package pe.edu.iestp.minimarket.repositorio;

import pe.edu.iestp.minimarket.modelo.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoRepositorio {

    // texto y categoria vacíos ("") significan "sin filtro"
    List<Producto> listar(String texto, String categoria);

    Optional<Producto> buscarPorId(long id);

    // Resta stock solo si alcanza. Devuelve false si no había suficiente.
    boolean descontarStock(long id, int cantidad);
}
