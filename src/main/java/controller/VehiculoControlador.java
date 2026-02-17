package controller;

import com.google.gson.Gson;
import dao.VehiculoDAO;
import model.Vehiculo;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/vehiculos")
public class VehiculoControlador extends HttpServlet {

    private VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private Gson gson = new Gson();

    private void configurarRespuesta(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }

    // LISTAR VEHÍCULOS (GET)
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        configurarRespuesta(response);
        List<Vehiculo> lista = vehiculoDAO.listar();
        response.getWriter().print(gson.toJson(lista));
    }

    // AGREGAR VEHÍCULO (POST)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        configurarRespuesta(response);
        try {
            // SOLUCIÓN: Leer el cuerpo de la petición como JSON usando GSON
            Vehiculo v = gson.fromJson(request.getReader(), Vehiculo.class);

            // Validamos que el estado no sea nulo antes de enviar al DAO
            if (v.getEstado() == null || v.getEstado().isEmpty()) {
                v.setEstado("disponible");
            }

            int res = vehiculoDAO.agregar(v);

            if (res > 0) {
                response.getWriter().print("{\"estado\": \"exito\"}");
            } else {
                response.getWriter().print("{\"estado\": \"error\", \"mensaje\": \"No se pudo insertar en la DB\"}");
            }

        } catch (Exception e) {
            e.printStackTrace(); // Esto ahora SÍ imprimirá el error en la consola de IntelliJ
            response.setStatus(500);
            response.getWriter().print("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    // ELIMINAR VEHÍCULO (DELETE)
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        configurarRespuesta(response);
        String idParam = request.getParameter("id");
        if (idParam != null) {
            // Debes agregar el método eliminar en VehiculoDAO similar al de ClienteDAO
            int res = vehiculoDAO.eliminar(Integer.parseInt(idParam));
            response.getWriter().print("{\"estado\": " + (res > 0 ? "\"exito\"" : "\"error\"") + "}");
        }
    }

    // ACTUALIZAR VEHÍCULO (PUT)
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        configurarRespuesta(response);
        try {
            // GSON mapea el JSON enviado (que ya debe incluir el ID) al objeto Vehiculo
            Vehiculo v = gson.fromJson(request.getReader(), Vehiculo.class);

            int res = vehiculoDAO.actualizar(v);

            if (res > 0) {
                response.getWriter().print("{\"estado\": \"exito\", \"mensaje\": \"Vehículo actualizado\"}");
            } else {
                response.setStatus(400);
                response.getWriter().print("{\"estado\": \"error\", \"mensaje\": \"No se encontró el vehículo para actualizar\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            response.getWriter().print("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setStatus(HttpServletResponse.SC_OK);
    }
}