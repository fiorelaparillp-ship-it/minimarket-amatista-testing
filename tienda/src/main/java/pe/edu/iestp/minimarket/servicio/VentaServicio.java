package pe.edu.iestp.minimarket.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.iestp.minimarket.modelo.Cliente;
import pe.edu.iestp.minimarket.modelo.Cotizacion;
import pe.edu.iestp.minimarket.modelo.Producto;
import pe.edu.iestp.minimarket.modelo.VentaRegistrada;
import pe.edu.iestp.minimarket.reglas.ReglaNegocioException;
import pe.edu.iestp.minimarket.reglas.ReglasVenta;
import pe.edu.iestp.minimarket.repositorio.ClienteRepositorio;
import pe.edu.iestp.minimarket.repositorio.ProductoRepositorio;
import pe.edu.iestp.minimarket.repositorio.VentaRepositorio;

@Service
public class VentaServicio {

    private final ClienteRepositorio clientes;
    private final ProductoRepositorio productos;
    private final VentaRepositorio ventas;
    private final ReglasVenta reglas = new ReglasVenta();

    public VentaServicio(ClienteRepositorio clientes, ProductoRepositorio productos,
                         VentaRepositorio ventas) {
        this.clientes = clientes;
        this.productos = productos;
        this.ventas = ventas;
    }

    public Cotizacion cotizar(long productoId, int cantidad) {
        Producto producto = productos.buscarPorId(productoId)
                .orElseThrow(() -> new ReglaNegocioException(404, "Producto no encontrado"));
        if (cantidad <= 0) {
            throw new ReglaNegocioException(400, "Cantidad inválida");
        }
        return reglas.cotizar(producto.precio(), cantidad);
    }

    // @Transactional: si algo falla, se deshacen TODOS los cambios (no queda stock descontado sin venta)
    @Transactional
    public VentaRegistrada registrar(String usuario, long productoId, int cantidad) {
        Cliente cliente = clientes.buscarPorUsuario(usuario == null ? "" : usuario.trim())
                .orElseThrow(() -> new ReglaNegocioException(404, "Cliente no existe"));
        Producto producto = productos.buscarPorId(productoId)
                .orElseThrow(() -> new ReglaNegocioException(404, "Producto no encontrado"));

        switch (reglas.validarCompra(cantidad, producto.stock(), !cliente.bloqueado())) {
            case CLIENTE_BLOQUEADO -> throw new ReglaNegocioException(403, "Cliente bloqueado");
            case CANTIDAD_INVALIDA -> throw new ReglaNegocioException(400, "Cantidad inválida");
            case EXCEDE_LIMITE -> throw new ReglaNegocioException(400,
                    "No se puede comprar más de " + ReglasVenta.MAX_POR_COMPRA + " unidades");
            case STOCK_INSUFICIENTE -> throw new ReglaNegocioException(400, "Stock insuficiente");
            case OK -> { }
        }

        Cotizacion cotizacion = reglas.cotizar(producto.precio(), cantidad);
        if (!productos.descontarStock(producto.id(), cantidad)) {
            throw new ReglaNegocioException(400, "Stock insuficiente");
        }
        long codigo = ventas.registrar(cliente.id(), producto.id(), cantidad, cotizacion);
        String mensaje = "Compra registrada: " + cantidad + " x " + producto.nombre()
                + " por S/ " + cotizacion.total().toPlainString();
        return new VentaRegistrada(codigo, mensaje, cotizacion.total());
    }
}
