package pe.edu.iestp.minimarket.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.iestp.minimarket.modelo.ProductoDto;
import pe.edu.iestp.minimarket.reglas.ReglaNegocioException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Sesión 3: pruebas del catálogo (búsqueda, filtro y estado de cada producto)
class ProductoServicioTest {

    private ProductoServicio servicio;

    @BeforeEach
    void preparar() {
        servicio = new ProductoServicio(new Falsos.Productos());
    }

    @Test
    @DisplayName("Sin filtros devuelve los 4 productos")
    void sinFiltros() {
        assertEquals(4, servicio.listar("", "").size());
        assertEquals(4, servicio.listar(null, null).size(), "null se trata como sin filtro");
    }

    @Test
    @DisplayName("Buscar por texto no distingue mayúsculas")
    void buscarPorTexto() {
        List<ProductoDto> resultado = servicio.listar("AGUA", "");
        assertEquals(1, resultado.size());
        assertEquals("Agua mineral 625 ml", resultado.get(0).nombre());
    }

    @Test
    @DisplayName("Filtrar por categoría, solo y combinado con el texto")
    void filtrarPorCategoria() {
        assertAll(
                () -> assertEquals(2, servicio.listar("", "Limpieza").size()),
                () -> assertEquals(1, servicio.listar("papel", "Limpieza").size()),
                () -> assertEquals(0, servicio.listar("papel", "Bebidas").size())
        );
    }

    @Test
    @DisplayName("Cada producto trae su estado: Disponible, Stock bajo o Agotado")
    void estadoDeCadaProducto() {
        assertAll(
                () -> assertEquals("Disponible", servicio.obtener(1).estado()),
                () -> assertEquals("Stock bajo", servicio.obtener(3).estado()),
                () -> assertEquals("Agotado", servicio.obtener(4).estado())
        );
    }

    @Test
    @DisplayName("Un producto que no existe da 404")
    void productoInexistente() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class, () -> servicio.obtener(99));
        assertEquals(404, e.getEstado());
        assertEquals("Producto no encontrado", e.getMessage());
    }
}
