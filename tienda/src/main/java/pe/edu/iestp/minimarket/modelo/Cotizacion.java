package pe.edu.iestp.minimarket.modelo;

import java.math.BigDecimal;

// El cálculo de una compra: subtotal, descuento por cantidad, IGV (18 %) y total
public record Cotizacion(BigDecimal subtotal, BigDecimal descuento, BigDecimal igv, BigDecimal total) {
}
