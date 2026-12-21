package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Page Object de registro.html (crear cuenta)
public class RegistroPagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By titulo = By.id("titulo");
    private final By campoNombre = By.id("nombre");
    private final By campoUsuario = By.id("usuario");
    private final By campoClave = By.id("clave");
    private final By botonRegistrar = By.id("btnRegistrar");
    private final By mensaje = By.id("mensaje");
    private final By mensajeError = By.id("error");

    public RegistroPagina(WebDriver driver) {
        super(driver);
    }

    // 2. ACCIONES
    public RegistroPagina abrir() {
        driver.get(direccion("registro.html"));
        return this;
    }

    public RegistroPagina registrar(String nombre, String usuario, String clave) {
        escribir(campoNombre, nombre);
        escribir(campoUsuario, usuario);
        escribir(campoClave, clave);
        hacerClic(botonRegistrar);
        return this;
    }

    // 3. LECTURAS
    public String leerTitulo() {
        return leerTexto(titulo);
    }

    public String leerMensaje() {
        return leerTexto(mensaje);
    }

    public String leerError() {
        return leerTexto(mensajeError);
    }
}
