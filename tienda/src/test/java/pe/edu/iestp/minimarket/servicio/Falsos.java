package pe.edu.iestp.minimarket.servicio;

import pe.edu.iestp.minimarket.modelo.Cliente;
import pe.edu.iestp.minimarket.modelo.Cotizacion;
import pe.edu.iestp.minimarket.modelo.Producto;
import pe.edu.iestp.minimarket.repositorio.ClienteRepositorio;
import pe.edu.iestp.minimarket.repositorio.ProductoRepositorio;
import pe.edu.iestp.minimarket.repositorio.VentaRepositorio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Repositorios FALSOS (en memoria) para probar los servicios sin base de datos.
// Así la prueba es rápida y no depende de MySQL.
final class Falsos {

    private Falsos() {
    }

    static class Clientes implements ClienteRepositorio {
        final Map<String, Cliente> datos = new HashMap<>();
        private long siguiente = 1;

        Clientes() {
            agregar("carla", "1234", "Carla Mamani", false);
            agregar("mario", "0000", "Mario Huanca", true);
        }

        void agregar(String usuario, String clave, String nombre, boolean bloqueado) {
            datos.put(usuario, new Cliente(siguiente++, usuario, clave, nombre, bloqueado));
        }

        @Override
        public Optional<Cliente> buscarPorUsuario(String usuario) {
            return Optional.ofNullable(datos.get(usuario));
        }

        @Override
        public void crear(String usuario, String clave, String nombre) {
            agregar(usuario, clave, nombre, false);
        }
    }

    static class Productos implements ProductoRepositorio {
        final Map<Long, Producto> datos = new LinkedHashMap<>();

        Productos() {
            poner(1, "Arroz extra 1 kg", "Abarrotes", "4.50", 50);
            poner(2, "Agua mineral 625 ml", "Bebidas", "1.50", 100);
            poner(3, "Detergente en polvo 500 g", "Limpieza", "6.80", 3);
            poner(4, "Papel higiénico x4", "Limpieza", "5.50", 0);
        }

        private void poner(long id, String nombre, String categoria, String precio, int stock) {
            datos.put(id, new Producto(id, nombre, categoria, new BigDecimal(precio), stock));
        }

        @Override
        public List<Producto> listar(String texto, String categoria) {
            List<Producto> resultado = new ArrayList<>();
            for (Producto p : datos.values()) {
                boolean coincideTexto = texto.isEmpty()
                        || p.nombre().toLowerCase().contains(texto.toLowerCase());
                boolean coincideCategoria = categoria.isEmpty() || p.categoria().equals(categoria);
                if (coincideTexto && coincideCategoria) {
                    resultado.add(p);
                }
            }
            return resultado;
        }

        @Override
        public Optional<Producto> buscarPorId(long id) {
            return Optional.ofNullable(datos.get(id));
        }

        @Override
        public boolean descontarStock(long id, int cantidad) {
            Producto p = datos.get(id);
            if (p == null || p.stock() < cantidad) {
                return false;
            }
            datos.put(id, new Producto(p.id(), p.nombre(), p.categoria(), p.precio(), p.stock() - cantidad));
            return true;
        }
    }

    static class Ventas implements VentaRepositorio {
        final List<String> registro = new ArrayList<>();

        @Override
        public long registrar(long clienteId, long productoId, int cantidad, Cotizacion c) {
            registro.add(clienteId + "|" + productoId + "|" + cantidad + "|" + c.total());
            return registro.size();
        }
    }
}
