package pe.edu.iestp.minimarket.reglas;

// Error de negocio con el código HTTP que debe devolver la API (400, 401, 403, 404, 409)
public class ReglaNegocioException extends RuntimeException {

    private final int estado;

    public ReglaNegocioException(int estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public int getEstado() {
        return estado;
    }
}
