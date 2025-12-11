package com.javatravel.dao;

import com.javatravel.model.Boleto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Boleto (ticket) entities.
 * Handles CRUD operations on the Boletos table.
 * Critical for seat state management: query on load, update on purchase.
 */
public class BoletoDAO {
    
    /**
     * Find a ticket by ID.
     */
    public static Boleto findById(int id) throws DatabaseException {
        String query = "SELECT * FROM Boletos WHERE id_boleto = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Boleto boleto = instantiateBoleto(rs);
                rs.close();
                stmt.close();
                return boleto;
            }
            rs.close();
            stmt.close();
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding ticket by ID: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all sold tickets for a specific trip.
     * Critical for SeatSelectionFrame to render initial RED seat states.
     */
    public static List<Boleto> findByViaje(int idViaje) throws DatabaseException {
        List<Boleto> boletos = new ArrayList<>();
        String query = "SELECT * FROM Boletos WHERE id_viaje = ? AND estado = 'Vendido'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, idViaje);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                boletos.add(instantiateBoleto(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding tickets by trip: " + e.getMessage(), e);
        }
        return boletos;
    }
    
    /**
     * Check if a specific seat is already sold in a trip.
     * Used to prevent double-booking the same seat.
     */
    public static boolean isSeatTaken(int idViaje, String numAsiento) throws DatabaseException {
        String query = "SELECT COUNT(*) as count FROM Boletos WHERE id_viaje = ? AND num_asiento = ? AND estado = 'Vendido'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, idViaje);
            stmt.setString(2, numAsiento);
            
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
            throw new DatabaseException("Error checking if seat is taken: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all tickets sold by a specific passenger (for history/receipts).
     */
    public static List<Boleto> findByPasajero(int idPasajero) throws DatabaseException {
        List<Boleto> boletos = new ArrayList<>();
        String query = "SELECT * FROM Boletos WHERE id_pasajero = ? AND estado = 'Vendido' ORDER BY id_viaje DESC";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, idPasajero);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                boletos.add(instantiateBoleto(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding tickets by passenger: " + e.getMessage(), e);
        }
        return boletos;
    }
    
    /**
     * Get total revenue (sum of all sold tickets).
     * Used in MainDashboard for daily sales metrics.
     */
    public static double getTotalRevenue() throws DatabaseException {
        String query = "SELECT COALESCE(SUM(precio_final), 0) as total FROM Boletos WHERE estado = 'Vendido'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                double total = rs.getDouble("total");
                rs.close();
                stmt.close();
                return total;
            }
            rs.close();
            stmt.close();
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error calculating total revenue: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get today's revenue.
     * Used in MainDashboard sales panel.
     */
    public static double getTodayRevenue() throws DatabaseException {
        // Use CAST for H2 compatibility
        String query = "SELECT COALESCE(SUM(precio_final), 0) as total FROM Boletos WHERE estado = 'Vendido' AND CAST(fecha_compra AS DATE) = CAST(CURRENT_TIMESTAMP AS DATE)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(query);
            if (rs.next()) {
                double total = rs.getDouble("total");
                rs.close();
                stmt.close();
                return total;
            }
            rs.close();
            stmt.close();
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error calculating today's revenue: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all tickets.
     */
    public static List<Boleto> getAll() throws DatabaseException {
        List<Boleto> boletos = new ArrayList<>();
        String query = "SELECT * FROM Boletos ORDER BY id_viaje, num_asiento";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                boletos.add(instantiateBoleto(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all tickets: " + e.getMessage(), e);
        }
        return boletos;
    }
    
    /**
     * Insert a new ticket.
     * After insertion, update Viaje.asientos_ocupados.
     */
    public static int insert(Boleto boleto) throws DatabaseException {
        String query = "INSERT INTO Boletos (id_viaje, id_pasajero, num_asiento, precio_final, estado, es_vip) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, boleto.getIdViaje());
            stmt.setInt(2, boleto.getIdPasajero());
            stmt.setString(3, boleto.getNumAsiento());
            stmt.setDouble(4, boleto.getPrecioFinal());
            stmt.setString(5, boleto.getEstado());
            stmt.setBoolean(6, boleto.isEsVIP());
            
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
            throw new DatabaseException("Error inserting ticket: " + e.getMessage(), e);
        }
    }
    
    /**
     * Update an existing ticket (e.g., mark as cancelled).
     */
    public static boolean update(Boleto boleto) throws DatabaseException {
        String query = "UPDATE Boletos SET id_viaje = ?, id_pasajero = ?, num_asiento = ?, precio_final = ?, estado = ?, es_vip = ? WHERE id_boleto = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, boleto.getIdViaje());
            stmt.setInt(2, boleto.getIdPasajero());
            stmt.setString(3, boleto.getNumAsiento());
            stmt.setDouble(4, boleto.getPrecioFinal());
            stmt.setString(5, boleto.getEstado());
            stmt.setBoolean(6, boleto.isEsVIP());
            stmt.setInt(7, boleto.getId());
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating ticket: " + e.getMessage(), e);
        }
    }
    
    /**
     * Delete a ticket by ID.
     */
    public static boolean delete(int id) throws DatabaseException {
        String query = "DELETE FROM Boletos WHERE id_boleto = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting ticket: " + e.getMessage(), e);
        }
    }
    
    /**
     * Helper method to instantiate Boleto from ResultSet.
     */
    private static Boleto instantiateBoleto(ResultSet rs) throws SQLException {
        return new Boleto(
            rs.getInt("id_boleto"),
            rs.getInt("id_viaje"),
            rs.getInt("id_pasajero"),
            rs.getString("num_asiento"),
            rs.getDouble("precio_final"),
            rs.getString("estado"),
            rs.getBoolean("es_vip")
        );
    }
}
