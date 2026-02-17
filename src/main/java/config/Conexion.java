package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {
    private static final String URL = "jdbc:mysql://localhost:3306/sistema_renta_vehiculos";
    private static final String USER = "root";
    private static final String PASS = "1234";

    public static Connection obtenerConexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Usamos una sola variable con todos los parámetros de zona horaria y seguridad
            String urlFull = "jdbc:mysql://localhost:3306/sistema_renta_vehiculos?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
            return DriverManager.getConnection(urlFull, "root", "1234");
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return null;
        }
    }
}
