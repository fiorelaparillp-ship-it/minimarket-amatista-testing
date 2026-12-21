package pe.edu.iestp.minimarket.modelo;

import java.math.BigDecimal;

// La respuesta al confirmar una compra
public record VentaRegistrada(long codigo, String mensaje, BigDecimal total) {
}
