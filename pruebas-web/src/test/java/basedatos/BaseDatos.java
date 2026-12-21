package basedatos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Datos de conexión a la base de datos de XAMPP. Si cambian, se cambian SOLO aquí.
public class BaseDatos {

    private static final String URL =
            "jdbc:mysql://localhost:3306/minimarket?useUnicode=true&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";          // XAMPP: root sin contraseña

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
