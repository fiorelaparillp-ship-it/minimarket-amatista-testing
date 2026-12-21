package pe.edu.iestp.minimarket.reglas;

import pe.edu.iestp.minimarket.modelo.Cotizacion;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Las reglas de negocio de la tienda. Son Java puro (sin base de datos), por eso se prueban con JUnit
// aplicando el método del camino básico. Ver docs/02-camino-basico.md
public class ReglasVenta {

    public static final int MAX_POR_COMPRA = 10;      // máximo de unidades por compra
    public static final int STOCK_BAJO = 5;           // hasta 5 unidades = "Stock bajo"
    public static final BigDecimal IGV = new BigDecimal("0.18");

    public enum Validacion {
        OK, CLIENTE_BLOQUEADO, CANTIDAD_INVALIDA, EXCEDE_LIMITE, STOCK_INSUFICIENTE
    }

    // 4 decisiones  ->  V(G) = 4 + 1 = 5 caminos independientes
    public Validacion validarCompra(int cantidad, int stock, boolean clienteActivo) {
        if (!clienteActivo) {                 // decisión 1
            return Validacion.CLIENTE_BLOQUEADO;
        }
        if (cantidad <= 0) {                  // decisión 2
            return Validacion.CANTIDAD_INVALIDA;
        }
        if (cantidad > MAX_POR_COMPRA) {      // decisión 3
            return Validacion.EXCEDE_LIMITE;
        }
        if (cantidad > stock) {               // decisión 4
            return Validacion.STOCK_INSUFICIENTE;
        }
        return Validacion.OK;
    }

    public boolean puedeComprar(int cantidad, int stock, boolean clienteActivo) {
        return validarCompra(cantidad, stock, clienteActivo) == Validacion.OK;
    }

    // 2 decisiones  ->  V(G) = 3
    public BigDecimal porcentajeDescuento(int cantidad) {
        if (cantidad >= 10) {                 // 10 o más unidades: 10 %
            return new BigDecimal("0.10");
        }
        if (cantidad >= 5) {                  // de 5 a 9 unidades: 5 %
            return new BigDecimal("0.05");
        }
        return BigDecimal.ZERO;
    }

    // subtotal - descuento = base; IGV = 18 % de la base; total = base + IGV (todo con 2 decimales)
    public Cotizacion cotizar(BigDecimal precio, int cantidad) {
        BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cantidad))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuento = subtotal.multiply(porcentajeDescuento(cantidad))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal base = subtotal.subtract(descuento);
        BigDecimal igv = base.multiply(IGV).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = base.add(igv);
        return new Cotizacion(subtotal, descuento, igv, total);
    }

    // 2 decisiones  ->  V(G) = 3
    public String estadoDeStock(int stock) {
        if (stock <= 0) {
            return "Agotado";
        }
        if (stock <= STOCK_BAJO) {
            return "Stock bajo";
        }
        return "Disponible";
    }
}
