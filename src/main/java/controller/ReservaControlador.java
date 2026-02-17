package controller;

import com.google.gson.Gson;
import dao.ReservaDAO;
import model.Reserva;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/reservas/*")

public class ReservaControlador extends HttpServlet {

    private ReservaDAO reservaDAO = new ReservaDAO();
    private Gson gson = new Gson();

    private void configurarRespuesta(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }

    // LISTAR RESERVAS (GET)
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        configurarRespuesta(response);
        // Nota: Asegúrate de implementar el método 'listar' en tu ReservaDAO con JOINs
        List<Reserva> lista = reservaDAO.listar();
        response.getWriter().print(gson.toJson(lista));
    }

    // REGISTRAR NUEVA RESERVA (POST)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        configurarRespuesta(response);
        try {
            // LEER EL JSON COMPLETO (Esto evita los null y el error 500)
            Reserva r = gson.fromJson(request.getReader(), Reserva.class);

            // Usamos los getters del objeto 'r' que GSON acaba de llenar
            int res = reservaDAO.crearReserva(
                    r.getIdCliente(),
                    r.getIdVehiculo(),
                    r.getFechaInicio(),
                    r.getFechaFin(),
                    r.getTotal()
            );

            if (res > 0) {
                response.getWriter().print("{\"estado\": \"exito\", \"mensaje\": \"Reserva guardada\"}");
            } else {
                response.setStatus(400);
                response.getWriter().print("{\"estado\": \"error\", \"mensaje\": \"No se pudo insertar en DB\"}");
            }
        } catch (Exception e) {
            e.printStackTrace(); // Vital para ver el error en la consola de IntelliJ
            response.setStatus(500);
            response.getWriter().print("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    // 🔹 ACTUALIZAR RESERVA (PUT)
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        configurarRespuesta(response);
        try {
            // LEER EL QUERY PARAMETER ID
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.setStatus(400);
                response.getWriter().print("{\"estado\":\"error\", \"mensaje\":\"ID requerido\"}");
                return;
            }

            // LEER EL JSON COMPLETO
            Reserva r = gson.fromJson(request.getReader(), Reserva.class);
            r.setId(Integer.parseInt(idParam)); // ← ESTABLECER EL ID

            int resultado = reservaDAO.actualizar(r);
            response.getWriter().print("{\"estado\":\"" + (resultado > 0 ? "exito" : "error") + "\"}");

        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }


    // 🔹 ELIMINAR RESERVA (DELETE)
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        configurarRespuesta(response);
        try {
            String pathInfo = request.getPathInfo(); // /{id}
            int id;

            if (pathInfo != null && pathInfo.length() > 1) {
                id = Integer.parseInt(pathInfo.substring(1));
            } else {
                id = Integer.parseInt(request.getParameter("id"));
            }

            int resultado = reservaDAO.eliminar(id);
            response.getWriter().print("{\"estado\":\"" + (resultado > 0 ? "exito" : "error") + "\"}");

        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().print("{\"error\":\"" + e.getMessage() + "\"}");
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