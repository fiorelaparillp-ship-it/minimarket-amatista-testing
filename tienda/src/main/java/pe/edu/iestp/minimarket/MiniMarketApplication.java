package pe.edu.iestp.minimarket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Arranca la tienda: API en /api/... y páginas web en http://localhost:8080/
@SpringBootApplication
public class MiniMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiniMarketApplication.class, args);
    }
}
