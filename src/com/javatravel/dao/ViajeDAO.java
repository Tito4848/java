package com.javatravel.dao;

import com.javatravel.model.Viaje;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Viaje (trip) entities.
 * Handles CRUD operations and schedule queries on the Viajes table.
 */
public class ViajeDAO {
    
    /**
     * Find a trip by ID.
     */
    public static Viaje findById(int id) throws DatabaseException {
        String query = "SELECT * FROM Viajes WHERE id_viaje = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Viaje viaje = instantiateViaje(rs);
                rs.close();
                stmt.close();
                return viaje;
            }
            rs.close();
            stmt.close();
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding trip by ID: " + e.getMessage(), e);
        }
    }
    
    /**
     * Find all trips for a specific route on a specific date.
     * Used by SearchPanel to display available trips.
     */
    public static List<Viaje> findByRouteAndDate(int idRuta, LocalDate fecha) throws DatabaseException {
        List<Viaje> viajes = new ArrayList<>();
        String query = "SELECT * FROM Viajes WHERE id_ruta = ? AND fecha = ? AND estado = 'Programado' ORDER BY hora";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, idRuta);
            stmt.setDate(2, java.sql.Date.valueOf(fecha));
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                viajes.add(instantiateViaje(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding trips by route and date: " + e.getMessage(), e);
        }
        return viajes;
    }
    
    /**
     * Find the next 3 trips from today.
     * Used in MainDashboard to display upcoming buses.
     */
    public static List<Viaje> findNextTrips(int limit) throws DatabaseException {
        List<Viaje> viajes = new ArrayList<>();
        String query = "SELECT * FROM Viajes WHERE fecha >= CURDATE() AND estado = 'Programado' ORDER BY fecha, hora LIMIT ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, limit);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                viajes.add(instantiateViaje(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding next trips: " + e.getMessage(), e);
        }
        return viajes;
    }
    
    /**
     * Check for schedule conflicts before inserting a new trip.
     * Prevents double-booking the same bus.
     */
    public static boolean hasConflict(int idBus, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) throws DatabaseException {
        String query = "SELECT COUNT(*) as count FROM Viajes WHERE id_bus = ? AND fecha = ? AND estado = 'Programado' AND " +
                      "((hora BETWEEN ? AND ?) OR (ADDTIME(hora, MAKETIME(?, 0, 0)) > ? AND hora < ?))";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, idBus);
            stmt.setDate(2, java.sql.Date.valueOf(fecha));
            stmt.setTime(3, java.sql.Time.valueOf(horaInicio));
            stmt.setTime(4, java.sql.Time.valueOf(horaFin));
            
            // Get hours from bus route
            stmt.setInt(5, 4); // Assuming typical trip is 4 hours (should come from Ruta object)
            stmt.setTime(6, java.sql.Time.valueOf(horaInicio));
            stmt.setTime(7, java.sql.Time.valueOf(horaFin));
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("count");
                rs.close();
                stmt.close();
                return count > 0;
            }
            rs.close();
            stmt.close();
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Error checking schedule conflict: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all trips.
     */
    public static List<Viaje> getAll() throws DatabaseException {
        List<Viaje> viajes = new ArrayList<>();
        String query = "SELECT * FROM Viajes ORDER BY fecha, hora";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                viajes.add(instantiateViaje(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all trips: " + e.getMessage(), e);
        }
        return viajes;
    }
    
    /**
     * Insert a new trip into the database.
     */
    public static int insert(Viaje viaje) throws DatabaseException {
        String query = "INSERT INTO Viajes (id_bus, id_ruta, fecha, hora, estado, asientos_ocupados) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, viaje.getIdBus());
            stmt.setInt(2, viaje.getIdRuta());
            stmt.setDate(3, java.sql.Date.valueOf(viaje.getFecha()));
            stmt.setTime(4, java.sql.Time.valueOf(viaje.getHora()));
            stmt.setString(5, viaje.getEstado());
            stmt.setInt(6, viaje.getAsientosOcupados());
            
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            int generatedId = -1;
            if (rs.next()) {
                generatedId = rs.getInt(1);
            }
            rs.close();
            stmt.close();
            return generatedId;
        } catch (SQLException e) {
            throw new DatabaseException("Error inserting trip: " + e.getMessage(), e);
        }
    }
    
    /**
     * Update an existing trip.
     */
    public static boolean update(Viaje viaje) throws DatabaseException {
        String query = "UPDATE Viajes SET id_bus = ?, id_ruta = ?, fecha = ?, hora = ?, estado = ?, asientos_ocupados = ? WHERE id_viaje = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, viaje.getIdBus());
            stmt.setInt(2, viaje.getIdRuta());
            stmt.setDate(3, java.sql.Date.valueOf(viaje.getFecha()));
            stmt.setTime(4, java.sql.Time.valueOf(viaje.getHora()));
            stmt.setString(5, viaje.getEstado());
            stmt.setInt(6, viaje.getAsientosOcupados());
            stmt.setInt(7, viaje.getId());
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating trip: " + e.getMessage(), e);
        }
    }
    
    /**
     * Delete a trip by ID.
     */
    public static boolean delete(int id) throws DatabaseException {
        String query = "DELETE FROM Viajes WHERE id_viaje = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting trip: " + e.getMessage(), e);
        }
    }
    
    /**
     * Helper method to instantiate Viaje from ResultSet.
     */
    private static Viaje instantiateViaje(ResultSet rs) throws SQLException {
        return new Viaje(
            rs.getInt("id_viaje"),
            rs.getInt("id_bus"),
            rs.getInt("id_ruta"),
            rs.getDate("fecha").toLocalDate(),
            rs.getTime("hora").toLocalTime(),
            rs.getString("estado"),
            rs.getInt("asientos_ocupados")
        );
    }
}
