package pe.edu.iestp.minimarket.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.iestp.minimarket.modelo.Cotizacion;
import pe.edu.iestp.minimarket.modelo.VentaRegistrada;
import pe.edu.iestp.minimarket.reglas.ReglaNegocioException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Sesión 3: AAA (Arrange, Act, Assert) probando VentaServicio con repositorios falsos
class VentaServicioTest {

    private Falsos.Clientes clientes;
    private Falsos.Productos productos;
    private Falsos.Ventas ventas;
    private VentaServicio servicio;

    @BeforeEach
    void preparar() {                       // Arrange
        clientes = new Falsos.Clientes();
        productos = new Falsos.Productos();
        ventas = new Falsos.Ventas();
        servicio = new VentaServicio(clientes, productos, ventas);
    }

    @Test
    @DisplayName("Una compra correcta guarda la venta y descuenta el stock")
    void compraCorrecta() {
        VentaRegistrada venta = servicio.registrar("carla", 1, 2);            // Act

        assertAll(                                                            // Assert
                () -> assertEquals(1, venta.codigo()),
                () -> assertEquals(new BigDecimal("10.62"), venta.total()),
                () -> assertEquals("Compra registrada: 2 x Arroz extra 1 kg por S/ 10.62", venta.mensaje()),
                () -> assertEquals(48, productos.datos.get(1L).stock(), "el stock baja de 50 a 48"),
                () -> assertEquals(1, ventas.registro.size())
        );
    }

    @Test
    @DisplayName("Cotizar 5 x S/ 4.50 aplica 5 % de descuento")
    void cotizar() {
        Cotizacion c = servicio.cotizar(1, 5);
        assertAll(
                () -> assertEquals(new BigDecimal("22.50"), c.subtotal()),
                () -> assertEquals(new BigDecimal("1.13"), c.descuento()),
                () -> assertEquals(new BigDecimal("3.85"), c.igv()),
                () -> assertEquals(new BigDecimal("25.22"), c.total())
        );
    }

    @Test
    @DisplayName("Un cliente bloqueado no puede comprar (403)")
    void clienteBloqueado() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar("mario", 1, 1));
        assertEquals(403, e.getEstado());
        assertEquals("Cliente bloqueado", e.getMessage());
    }

    @Test
    @DisplayName("Cliente que no existe (404)")
    void clienteInexistente() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar("nadie", 1, 1));
        assertEquals(404, e.getEstado());
        assertEquals("Cliente no existe", e.getMessage());
    }

    @Test
    @DisplayName("Producto que no existe (404)")
    void productoInexistente() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar("carla", 99, 1));
        assertEquals(404, e.getEstado());
        assertEquals("Producto no encontrado", e.getMessage());
    }

    @Test
    @DisplayName("Cantidad 0 es inválida (400)")
    void cantidadInvalida() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar("carla", 1, 0));
        assertEquals(400, e.getEstado());
        assertEquals("Cantidad inválida", e.getMessage());
    }

    @Test
    @DisplayName("Más de 10 unidades no se puede (400)")
    void masDelLimite() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar("carla", 2, 11));
        assertEquals(400, e.getEstado());
        assertEquals("No se puede comprar más de 10 unidades", e.getMessage());
    }

    @Test
    @DisplayName("Sin stock suficiente (400) y no se cambia nada")
    void stockInsuficiente() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar("carla", 3, 4));        // el detergente tiene stock 3
        assertEquals(400, e.getEstado());
        assertEquals("Stock insuficiente", e.getMessage());
        assertEquals(3, productos.datos.get(3L).stock(), "el stock no debe cambiar");
        assertTrue(ventas.registro.isEmpty(), "no debe guardarse ninguna venta");
    }

    @Test
    @DisplayName("Un producto agotado no se puede comprar")
    void productoAgotado() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar("carla", 4, 1));
        assertEquals("Stock insuficiente", e.getMessage());
    }

    @Test
    @DisplayName("Cotizar con producto inexistente (404) o cantidad inválida (400)")
    void cotizarConErrores() {
        assertAll(
                () -> assertEquals(404, assertThrows(ReglaNegocioException.class,
                        () -> servicio.cotizar(99, 1)).getEstado()),
                () -> assertEquals(400, assertThrows(ReglaNegocioException.class,
                        () -> servicio.cotizar(1, 0)).getEstado())
        );
    }
}
