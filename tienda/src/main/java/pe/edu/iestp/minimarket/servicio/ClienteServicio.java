package pe.edu.iestp.minimarket.servicio;

import org.springframework.stereotype.Service;
import pe.edu.iestp.minimarket.modelo.Cliente;
import pe.edu.iestp.minimarket.reglas.ReglaNegocioException;
import pe.edu.iestp.minimarket.repositorio.ClienteRepositorio;

@Service
public class ClienteServicio {

    private final ClienteRepositorio clientes;

    public ClienteServicio(ClienteRepositorio clientes) {
        this.clientes = clientes;
    }

    public Cliente ingresar(String usuario, String clave) {
        if (vacio(usuario) || vacio(clave)) {
            throw new ReglaNegocioException(400, "Complete todos los campos");
        }
        Cliente cliente = clientes.buscarPorUsuario(usuario.trim()).orElse(null);
        if (cliente == null || !cliente.clave().equals(clave)) {
            throw new ReglaNegocioException(401, "Usuario o clave incorrectos");
        }
        if (cliente.bloqueado()) {
            throw new ReglaNegocioException(403, "Usuario bloqueado");
        }
        return cliente;
    }

    public void registrar(String nombre, String usuario, String clave) {
        if (vacio(nombre) || vacio(usuario) || vacio(clave)) {
            throw new ReglaNegocioException(400, "Complete todos los campos");
        }
        if (clientes.buscarPorUsuario(usuario.trim()).isPresent()) {
            throw new ReglaNegocioException(409, "El usuario ya existe");
        }
        clientes.crear(usuario.trim(), clave, nombre.trim());
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
