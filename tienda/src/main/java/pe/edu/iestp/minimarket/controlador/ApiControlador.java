package pe.edu.iestp.minimarket.controlador;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.iestp.minimarket.modelo.Cliente;
import pe.edu.iestp.minimarket.modelo.Cotizacion;
import pe.edu.iestp.minimarket.modelo.ProductoDto;
import pe.edu.iestp.minimarket.modelo.VentaRegistrada;
import pe.edu.iestp.minimarket.servicio.ClienteServicio;
import pe.edu.iestp.minimarket.servicio.ProductoServicio;
import pe.edu.iestp.minimarket.servicio.VentaServicio;

import java.util.List;
import java.util.Map;

// Todos los endpoints de la API. La lógica está en los servicios; aquí solo se recibe y se responde.
@RestController
@RequestMapping("/api")
public class ApiControlador {

    // Datos que llegan en el cuerpo (JSON) de las peticiones POST
    public record LoginSolicitud(String usuario, String clave) { }

    public record RegistroSolicitud(String nombre, String usuario, String clave) { }

    public record VentaSolicitud(String usuario, long productoId, int cantidad) { }

    private final ClienteServicio clientes;
    private final ProductoServicio productos;
    private final VentaServicio ventas;

    public ApiControlador(ClienteServicio clientes, ProductoServicio productos, VentaServicio ventas) {
        this.clientes = clientes;
        this.productos = productos;
        this.ventas = ventas;
    }

    // POST /api/auth/login   {"usuario":"carla","clave":"1234"}
    @PostMapping("/auth/login")
    public Map<String, String> login(@RequestBody LoginSolicitud solicitud) {
        Cliente cliente = clientes.ingresar(solicitud.usuario(), solicitud.clave());
        return Map.of("usuario", cliente.usuario(), "nombre", cliente.nombre());
    }

    // POST /api/clientes   {"nombre":"...","usuario":"...","clave":"..."}
    @PostMapping("/clientes")
    public ResponseEntity<Map<String, String>> registrar(@RequestBody RegistroSolicitud solicitud) {
        clientes.registrar(solicitud.nombre(), solicitud.usuario(), solicitud.clave());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "usuario", solicitud.usuario().trim(),
                "mensaje", "Cuenta creada para " + solicitud.usuario().trim()));
    }

    // GET /api/productos?texto=arroz&categoria=Abarrotes   (los dos filtros son opcionales)
    @GetMapping("/productos")
    public List<ProductoDto> productos(@RequestParam(defaultValue = "") String texto,
                                       @RequestParam(defaultValue = "") String categoria) {
        return productos.listar(texto, categoria);
    }

    // GET /api/productos/3
    @GetMapping("/productos/{id}")
    public ProductoDto producto(@PathVariable long id) {
        return productos.obtener(id);
    }

    // GET /api/compras/cotizar?productoId=1&cantidad=5
    @GetMapping("/compras/cotizar")
    public Cotizacion cotizar(@RequestParam long productoId, @RequestParam int cantidad) {
        return ventas.cotizar(productoId, cantidad);
    }

    // POST /api/ventas   {"usuario":"carla","productoId":1,"cantidad":2}
    @PostMapping("/ventas")
    public ResponseEntity<VentaRegistrada> vender(@RequestBody VentaSolicitud solicitud) {
        VentaRegistrada venta = ventas.registrar(solicitud.usuario(), solicitud.productoId(),
                solicitud.cantidad());
        return ResponseEntity.status(HttpStatus.CREATED).body(venta);
    }
}
