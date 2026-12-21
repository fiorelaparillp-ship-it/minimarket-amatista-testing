package utilidades;

import org.testng.TestNG;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Ejecuta una suite de TestNG y genera el reporte HTML en pruebas-web/test-output
// (funciona aunque IntelliJ use la carpeta raíz o la carpeta pruebas-web como directorio de trabajo)
public class Ejecutar {

    static void correr(String archivoSuite) {
        String base = Files.exists(Path.of("suites")) ? "." : "pruebas-web";
        TestNG testng = new TestNG();
        testng.setTestSuites(List.of(base + "/suites/" + archivoSuite));
        testng.setOutputDirectory(base + "/test-output");
        testng.run();
    }
}
