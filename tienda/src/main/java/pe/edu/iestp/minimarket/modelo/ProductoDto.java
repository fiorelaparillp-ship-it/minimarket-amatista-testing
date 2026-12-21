package pe.edu.iestp.minimarket.modelo;

import java.math.BigDecimal;

// Lo que ve el catálogo: el producto más su estado (Disponible, Stock bajo, Agotado)
public record ProductoDto(long id, String nombre, String categoria, BigDecimal precio,
                          int stock, String estado) {
}
