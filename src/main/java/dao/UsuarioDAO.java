package dao;

import config.Conexion;
import model.Usuario;
import java.sql.*;

public class UsuarioDAO {
    public Usuario validar(String correo, String clave) {
        Usuario user = null;
        // Cambiamos 'email' por 'correo' según tu query de MySQL
        String sql = "SELECT * FROM usuarios WHERE correo = ? AND clave = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);
            ps.setString(2, clave);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                user = new Usuario();
                user.setId(rs.getInt("id"));
                user.setNombre(rs.getString("nombre"));
                user.setCorreo(rs.getString("correo")); // Coincide con tu DB
            }
        } catch (SQLException e) {
            System.out.println("Error en Login: " + e.getMessage());
        }
        return user;
    }
}