package dao;

import config.Conexion;
import model.Reserva;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    public int crearReserva(int idCliente, int idVehiculo, String fechaInicio, String fechaFin, double total) {
        String sql = "INSERT INTO reservas (id_cliente, id_vehiculo, fecha_inicio, fecha_fin, total) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Validación simple: Si los IDs son 0, no intentar insertar
            if (idCliente == 0 || idVehiculo == 0) {
                System.out.println("Error: ID de cliente o vehículo es 0");
                return 0;
            }

            ps.setInt(1, idCliente);
            ps.setInt(2, idVehiculo);
            ps.setString(3, fechaInicio);
            ps.setString(4, fechaFin);
            ps.setDouble(5, total);

            return ps.executeUpdate();
        } catch (SQLException e) {
            // Esto te dirá en IntelliJ si el error es por Llave Foránea o Formato
            System.out.println("Error SQL en crearReserva: " + e.getMessage());
            return 0;
        }
    }
    // 🔹 ACTUALIZAR RESERVA
    public int actualizar(Reserva r) {
        String sql = "UPDATE reservas SET id_cliente=?, id_vehiculo=?, fecha_inicio=?, fecha_fin=?, total=? WHERE id=?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, r.getIdCliente());
            ps.setInt(2, r.getIdVehiculo());
            ps.setString(3, r.getFechaInicio());
            ps.setString(4, r.getFechaFin());
            ps.setDouble(5, r.getTotal());
            ps.setInt(6, r.getId());

            return ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al actualizar reserva: " + e.getMessage());
            return 0;
        }
    }

    // 🔹 ELIMINAR RESERVA
    public int eliminar(int id) {
        String sql = "DELETE FROM reservas WHERE id=?";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al eliminar reserva: " + e.getMessage());
            return 0;
        }
    }

    public List<Reserva> listar() {
        List<Reserva> lista = new ArrayList<>();
        // Traemos r.* para asegurar que tenemos fecha_inicio y fecha_fin
        String sql = "SELECT r.*, c.nombre as cliente, CONCAT(v.marca, ' ', v.modelo) as vehiculo " +
                "FROM reservas r " +
                "JOIN clientes c ON r.id_cliente = c.id " +
                "JOIN vehiculos v ON r.id_vehiculo = v.id";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Reserva r = new Reserva();
                r.setId(rs.getInt("id"));
                r.setIdCliente(rs.getInt("id_cliente"));
                r.setIdVehiculo(rs.getInt("id_vehiculo"));
                r.setFechaInicio(rs.getString("fecha_inicio")); // ¡IMPORTANTE AGREGAR ESTO!
                r.setFechaFin(rs.getString("fecha_fin"));       // ¡IMPORTANTE AGREGAR ESTO!
                r.setNombreCliente(rs.getString("cliente"));
                r.setVehiculoInfo(rs.getString("vehiculo"));
                r.setTotal(rs.getDouble("total"));
                lista.add(r);
            }
        } catch (SQLException e) {
            System.out.println("Error en ReservasDAO listar: " + e.getMessage());
        }
        return lista;
    }
}