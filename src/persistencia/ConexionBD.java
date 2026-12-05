package persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Apunta al puerto 3307 de tu XAMPP y a la base arena_poo
    private static final String URL = "jdbc:mysql://localhost:3307/arena_poo?serverTimezone=UTC";
    private static final String USER = "arena_user";
    private static final String PASS = "ArenaPOO_2026!";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}