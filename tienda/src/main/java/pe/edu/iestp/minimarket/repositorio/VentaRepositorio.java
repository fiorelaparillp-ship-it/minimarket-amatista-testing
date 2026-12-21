package pe.edu.iestp.minimarket.repositorio;

import pe.edu.iestp.minimarket.modelo.Cotizacion;

public interface VentaRepositorio {

    // Guarda la venta y devuelve su código (el id con que quedó en la tabla "ventas")
    long registrar(long clienteId, long productoId, int cantidad, Cotizacion cotizacion);
}
