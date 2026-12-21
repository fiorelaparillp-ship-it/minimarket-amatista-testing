package pe.edu.iestp.minimarket.modelo;

// Un cliente tal como está en la tabla "clientes"
public record Cliente(long id, String usuario, String clave, String nombre, boolean bloqueado) {
}
