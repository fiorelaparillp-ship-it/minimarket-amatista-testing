package pe.edu.iestp.minimarket.repositorio;

import pe.edu.iestp.minimarket.modelo.Cliente;

import java.util.Optional;

public interface ClienteRepositorio {

    Optional<Cliente> buscarPorUsuario(String usuario);

    void crear(String usuario, String clave, String nombre);
}
