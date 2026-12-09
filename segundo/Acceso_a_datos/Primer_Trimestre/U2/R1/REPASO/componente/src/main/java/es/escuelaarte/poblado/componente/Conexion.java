package es.escuelaarte.poblado.componente;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexion {
    private static final String URL = "jdbc:mysql://localhost:3307/poblado?characterEncoding=UTF-8";
    private Conexion() {}
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL, "alumno", "navidad");
    }
}
