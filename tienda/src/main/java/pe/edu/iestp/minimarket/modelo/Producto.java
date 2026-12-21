package pe.edu.iestp.minimarket.modelo;

import java.math.BigDecimal;

// Un producto tal como está en la tabla "productos"
public record Producto(long id, String nombre, String categoria, BigDecimal precio, int stock) {
}
