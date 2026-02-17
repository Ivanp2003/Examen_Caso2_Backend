package controller;

import dao.ClienteDAO;
import model.Cliente;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import com.google.gson.Gson;

@WebServlet("/api/clientes")
public class ClienteControlador extends HttpServlet {

    private ClienteDAO clienteDAO = new ClienteDAO();
    private Gson gson = new Gson();

    // 🔹 LISTAR CLIENTES
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(clienteDAO.listar()));
    }

    // 🔹 AGREGAR CLIENTE
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Cliente cliente = leerJson(request);
        int resultado = clienteDAO.agregar(cliente);

        response.setContentType("application/json");
        response.getWriter().write("{\"success\":" + (resultado > 0) + "}");
    }

    // 🔹 ACTUALIZAR CLIENTE
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Cliente cliente = leerJson(request);
        int resultado = clienteDAO.actualizar(cliente);

        response.setContentType("application/json");
        response.getWriter().write("{\"success\":" + (resultado > 0) + "}");
    }

    // 🔹 ELIMINAR CLIENTE
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = Integer.parseInt(request.getParameter("id"));
        int resultado = clienteDAO.eliminar(id);

        response.setContentType("application/json");
        response.getWriter().write("{\"success\":" + (resultado > 0) + "}");
    }

    // 🔹 Leer JSON del body
    private Cliente leerJson(HttpServletRequest request) throws IOException {
        BufferedReader reader = request.getReader();
        return gson.fromJson(reader, Cliente.class);
    }
}
