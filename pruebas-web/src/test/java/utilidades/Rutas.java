package utilidades;

import java.nio.file.Files;
import java.nio.file.Path;

// Encuentra la carpeta del módulo pruebas-web, sin importar desde dónde ejecute IntelliJ
// (la carpeta de trabajo puede ser pruebas-web, la raíz del proyecto o la carpeta que la contiene)
public class Rutas {

    public static Path moduloPruebas() {
        for (String candidato : new String[] {".", "pruebas-web", "MiniMarketAmatista/pruebas-web"}) {
            Path carpeta = Path.of(candidato);
            if (Files.exists(carpeta.resolve("suites"))) {
                return carpeta;
            }
        }
        return Path.of("pruebas-web");
    }
}
