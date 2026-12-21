package pe.edu.iestp.minimarket.reglas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pe.edu.iestp.minimarket.modelo.Cotizacion;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

// Sesión 3: anotaciones y aserciones de JUnit sobre el descuento, el IGV y el estado del stock
class ReglasVentaCalculosTest {

    private ReglasVenta reglas;

    @BeforeEach
    void preparar() {
        reglas = new ReglasVenta();
    }

    @ParameterizedTest(name = "{0} unidades -> descuento {1}")
    @CsvSource({"1, 0.00", "4, 0.00", "5, 0.05", "9, 0.05", "10, 0.10", "12, 0.10"})
    @DisplayName("Descuento por cantidad (bordes: 4/5 y 9/10)")
    void descuentoPorCantidad(int cantidad, String esperado) {
        // compareTo (y no equals) porque 0.0 y 0.00 son el mismo número
        assertEquals(0, new BigDecimal(esperado).compareTo(reglas.porcentajeDescuento(cantidad)));
    }

    @Test
    @DisplayName("Cotización sin descuento: 2 x S/ 4.50")
    void cotizacionSinDescuento() {
        Cotizacion c = reglas.cotizar(new BigDecimal("4.50"), 2);
        assertAll(
                () -> assertEquals(new BigDecimal("9.00"), c.subtotal()),
                () -> assertEquals(new BigDecimal("0.00"), c.descuento()),
                () -> assertEquals(new BigDecimal("1.62"), c.igv()),
                () -> assertEquals(new BigDecimal("10.62"), c.total())
        );
    }

    @Test
    @DisplayName("Cotización con 5 % de descuento: 5 x S/ 9.90 (redondeo hacia arriba)")
    void cotizacionConCincoPorCiento() {
        Cotizacion c = reglas.cotizar(new BigDecimal("9.90"), 5);
        assertAll(
                () -> assertEquals(new BigDecimal("49.50"), c.subtotal()),
                () -> assertEquals(new BigDecimal("2.48"), c.descuento()),   // 2.475 se redondea a 2.48
                () -> assertEquals(new BigDecimal("8.46"), c.igv()),
                () -> assertEquals(new BigDecimal("55.48"), c.total())
        );
    }

    @Test
    @DisplayName("Cotización con 10 % de descuento: 10 x S/ 1.50")
    void cotizacionConDiezPorCiento() {
        Cotizacion c = reglas.cotizar(new BigDecimal("1.50"), 10);
        assertAll(
                () -> assertEquals(new BigDecimal("15.00"), c.subtotal()),
                () -> assertEquals(new BigDecimal("1.50"), c.descuento()),
                () -> assertEquals(new BigDecimal("2.43"), c.igv()),
                () -> assertEquals(new BigDecimal("15.93"), c.total())
        );
    }

    @ParameterizedTest(name = "stock {0} -> {1}")
    @CsvSource({"-1, Agotado", "0, Agotado", "1, Stock bajo", "5, Stock bajo", "6, Disponible", "50, Disponible"})
    @DisplayName("Estado del stock (bordes: 0/1 y 5/6)")
    void estadoDeStock(int stock, String esperado) {
        assertEquals(esperado, reglas.estadoDeStock(stock));
    }
}
