package pe.edu.iestp.minimarket.servicio;

import org.springframework.stereotype.Service;
import pe.edu.iestp.minimarket.modelo.Producto;
import pe.edu.iestp.minimarket.modelo.ProductoDto;
import pe.edu.iestp.minimarket.reglas.ReglaNegocioException;
import pe.edu.iestp.minimarket.reglas.ReglasVenta;
import pe.edu.iestp.minimarket.repositorio.ProductoRepositorio;

import java.util.List;

@Service
public class ProductoServicio {

    private final ProductoRepositorio productos;
    private final ReglasVenta reglas = new ReglasVenta();

    public ProductoServicio(ProductoRepositorio productos) {
        this.productos = productos;
    }

    public List<ProductoDto> listar(String texto, String categoria) {
        String t = texto == null ? "" : texto.trim();
        String c = categoria == null ? "" : categoria.trim();
        return productos.listar(t, c).stream().map(this::aDto).toList();
    }

    public ProductoDto obtener(long id) {
        Producto producto = productos.buscarPorId(id)
                .orElseThrow(() -> new ReglaNegocioException(404, "Producto no encontrado"));
        return aDto(producto);
    }

    private ProductoDto aDto(Producto p) {
        return new ProductoDto(p.id(), p.nombre(), p.categoria(), p.precio(), p.stock(),
                reglas.estadoDeStock(p.stock()));
    }
}
