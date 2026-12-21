package pe.edu.iestp.minimarket.servicio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.iestp.minimarket.modelo.Cliente;
import pe.edu.iestp.minimarket.reglas.ReglaNegocioException;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Sesión 3: pruebas del login y del registro de clientes (aserciones y excepciones)
class ClienteServicioTest {

    private Falsos.Clientes repositorio;
    private ClienteServicio servicio;

    @BeforeEach
    void preparar() {
        repositorio = new Falsos.Clientes();
        servicio = new ClienteServicio(repositorio);
    }

    private int estadoAlIngresar(String usuario, String clave) {
        return assertThrows(ReglaNegocioException.class,
                () -> servicio.ingresar(usuario, clave)).getEstado();
    }

    @Test
    @DisplayName("Un cliente activo con su clave correcta ingresa")
    void ingresaCorrectamente() {
        Cliente cliente = servicio.ingresar("carla", "1234");
        assertEquals("Carla Mamani", cliente.nombre());
    }

    @Test
    @DisplayName("Errores de ingreso: clave mala (401), usuario que no existe (401), bloqueado (403), vacíos (400)")
    void erroresDeIngreso() {
        assertAll(
                () -> assertEquals(401, estadoAlIngresar("carla", "xxxx"), "clave incorrecta"),
                () -> assertEquals(401, estadoAlIngresar("nadie", "1234"), "usuario inexistente"),
                () -> assertEquals(403, estadoAlIngresar("mario", "0000"), "cliente bloqueado"),
                () -> assertEquals(400, estadoAlIngresar("", "1234"), "usuario vacío"),
                () -> assertEquals(400, estadoAlIngresar("carla", " "), "clave en blanco"),
                () -> assertEquals(400, estadoAlIngresar(null, null), "todo nulo")
        );
    }

    @Test
    @DisplayName("Registrar crea el cliente (se quitan los espacios sobrantes)")
    void registraUnCliente() {
        servicio.registrar("  Usuario De Prueba ", " prueba_auto ", "clave123");

        Cliente creado = repositorio.datos.get("prueba_auto");
        assertAll(
                () -> assertEquals("Usuario De Prueba", creado.nombre()),
                () -> assertEquals("clave123", creado.clave()),
                () -> assertEquals(false, creado.bloqueado())
        );
    }

    @Test
    @DisplayName("No se puede repetir un usuario (409) y el original no cambia")
    void usuarioRepetido() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrar("Otra Carla", "carla", "9999"));
        assertEquals(409, e.getEstado());
        assertEquals("El usuario ya existe", e.getMessage());
        assertEquals("Carla Mamani", repositorio.datos.get("carla").nombre());
    }

    @Test
    @DisplayName("Registrar con campos vacíos da 400 y no crea nada")
    void camposVacios() {
        int antes = repositorio.datos.size();
        assertAll(
                () -> assertEquals(400, assertThrows(ReglaNegocioException.class,
                        () -> servicio.registrar("", "nuevo1", "x")).getEstado(), "sin nombre"),
                () -> assertEquals(400, assertThrows(ReglaNegocioException.class,
                        () -> servicio.registrar("Nombre", "", "x")).getEstado(), "sin usuario"),
                () -> assertEquals(400, assertThrows(ReglaNegocioException.class,
                        () -> servicio.registrar("Nombre", "nuevo2", "")).getEstado(), "sin clave"),
                () -> assertTrue(repositorio.datos.size() == antes, "no debe crearse ningún cliente")
        );
    }
}
