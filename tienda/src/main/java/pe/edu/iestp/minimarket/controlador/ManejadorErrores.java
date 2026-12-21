package pe.edu.iestp.minimarket.controlador;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.iestp.minimarket.reglas.ReglaNegocioException;

import java.util.Map;

// Convierte los errores de negocio en respuestas JSON: {"mensaje": "..."} con su código HTTP
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> negocio(ReglaNegocioException e) {
        return ResponseEntity.status(e.getEstado()).body(Map.of("mensaje", e.getMessage()));
    }
}
