package pe.edu.iestp.minimarket.reglas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pe.edu.iestp.minimarket.reglas.ReglasVenta.Validacion;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Sesiones 2 y 3: caja blanca (método del camino básico) con JUnit.
// validarCompra tiene 4 decisiones  ->  V(G) = 4 + 1 = 5 caminos independientes.
// Ver docs/02-camino-basico.md
class ReglasVentaCaminoBasicoTest {

    private ReglasVenta reglas;

    // Arrange común: se ejecuta antes de CADA prueba
    @BeforeEach
    void preparar() {
        reglas = new ReglasVenta();
    }

    // ---------- Los 5 caminos independientes ----------

    @Test
    @DisplayName("Camino 1: cliente bloqueado -> CLIENTE_BLOQUEADO")
    void camino1_clienteBloqueado() {
        assertEquals(Validacion.CLIENTE_BLOQUEADO, reglas.validarCompra(1, 10, false));
    }

    @Test
    @DisplayName("Camino 2: cliente activo pero cantidad 0 -> CANTIDAD_INVALIDA")
    void camino2_cantidadInvalida() {
        assertEquals(Validacion.CANTIDAD_INVALIDA, reglas.validarCompra(0, 10, true));
    }

    @Test
    @DisplayName("Camino 3: cantidad mayor al máximo por compra -> EXCEDE_LIMITE")
    void camino3_excedeElLimite() {
        assertEquals(Validacion.EXCEDE_LIMITE, reglas.validarCompra(11, 50, true));
    }

    @Test
    @DisplayName("Camino 4: cantidad mayor al stock -> STOCK_INSUFICIENTE")
    void camino4_stockInsuficiente() {
        assertEquals(Validacion.STOCK_INSUFICIENTE, reglas.validarCompra(5, 3, true));
    }

    @Test
    @DisplayName("Camino 5: todo correcto -> OK")
    void camino5_compraPermitida() {
        assertEquals(Validacion.OK, reglas.validarCompra(2, 10, true));
    }

    // ---------- Valores límite: una prueba, muchas filas ----------

    @ParameterizedTest(name = "cantidad {0} con stock {1} -> {2}")
    @CsvSource({
            "-1, 10, CANTIDAD_INVALIDA",
            " 0, 10, CANTIDAD_INVALIDA",
            " 1, 10, OK",
            "10, 10, OK",
            "11, 50, EXCEDE_LIMITE",
            " 3,  3, OK",
            " 4,  3, STOCK_INSUFICIENTE",
            " 1,  0, STOCK_INSUFICIENTE"
    })
    @DisplayName("Valores límite de cantidad y stock")
    void valoresLimite(int cantidad, int stock, Validacion esperado) {
        assertEquals(esperado, reglas.validarCompra(cantidad, stock, true));
    }

    @Test
    @DisplayName("puedeComprar responde true solo cuando todo está bien")
    void puedeComprar() {
        assertAll(
                () -> assertTrue(reglas.puedeComprar(2, 10, true), "compra normal"),
                () -> assertFalse(reglas.puedeComprar(2, 10, false), "cliente bloqueado"),
                () -> assertFalse(reglas.puedeComprar(0, 10, true), "cantidad 0"),
                () -> assertFalse(reglas.puedeComprar(11, 50, true), "pasa el límite"),
                () -> assertFalse(reglas.puedeComprar(5, 3, true), "sin stock")
        );
    }
}
