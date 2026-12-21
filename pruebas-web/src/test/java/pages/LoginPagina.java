package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Page Object de index.html (inicio de sesión)
public class LoginPagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By titulo = By.id("titulo");
    private final By campoUsuario = By.id("usuario");
    private final By campoClave = By.id("clave");
    private final By botonIngresar = By.id("btnIngresar");
    private final By mensajeError = By.id("error");
    private final By enlaceRegistro = By.id("enlaceRegistro");

    public LoginPagina(WebDriver driver) {
        super(driver);
    }

    // 2. ACCIONES
    public LoginPagina abrir() {
        driver.get(direccion("index.html"));
        return this;
    }

    // Ingreso correcto: termina en el catálogo
    public CatalogoPagina iniciarSesion(String usuario, String clave) {
        intentarIniciarSesion(usuario, clave);
        return new CatalogoPagina(driver);
    }

    // Ingreso que puede fallar: se queda en la misma página
    public LoginPagina intentarIniciarSesion(String usuario, String clave) {
        escribir(campoUsuario, usuario);
        escribir(campoClave, clave);
        hacerClic(botonIngresar);
        return this;
    }

    public RegistroPagina irARegistro() {
        hacerClic(enlaceRegistro);
        return new RegistroPagina(driver);
    }

    // 3. LECTURAS
    public String leerTitulo() {
        return leerTexto(titulo);
    }

    public String leerError() {
        return leerTexto(mensajeError);
    }
}
