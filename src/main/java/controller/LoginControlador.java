package controller;

import com.google.gson.Gson;
import dao.UsuarioDAO;
import model.Usuario;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/login")
public class LoginControlador extends HttpServlet {
    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // React envía { "email": "...", "clave": "..." }
        Usuario credenciales = gson.fromJson(request.getReader(), Usuario.class);

        Usuario userValidado = usuarioDAO.validar(credenciales.getCorreo(), credenciales.getClave());

        if (userValidado != null) {
            // Login exitoso
            response.getWriter().print("{\"estado\": \"exito\", \"mensaje\": \"Bienvenido " + userValidado.getNombre() + "\"}");
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().print("{\"estado\": \"error\", \"mensaje\": \"Credenciales inválidas\"}");
        }
    }
}