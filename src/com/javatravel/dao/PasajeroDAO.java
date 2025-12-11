package com.javatravel.dao;

import com.javatravel.model.Pasajero;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Pasajero (passenger) entities.
 * Handles CRUD operations and queries on the Pasajeros table.
 */
public class PasajeroDAO {
    
    /**
     * Find a passenger by DNI.
     * Used for auto-complete when entering ticket data.
     */
    public static Pasajero findByDNI(String dni) throws DatabaseException {
        String query = "SELECT * FROM Pasajeros WHERE dni = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, dni);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Pasajero pasajero = new Pasajero(
                    rs.getInt("id_pasajero"),
                    rs.getString("dni"),
                    rs.getString("nombre"),
                    rs.getDate("fecha_nacimiento").toLocalDate(),
                    rs.getString("tipo_pasajero")
                );
                rs.close();
                stmt.close();
                return pasajero;
            }
            rs.close();
            stmt.close();
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding passenger by DNI: " + e.getMessage(), e);
        }
    }
    
    /**
     * Find a passenger by ID.
     */
    public static Pasajero findById(int id) throws DatabaseException {
        String query = "SELECT * FROM Pasajeros WHERE id_pasajero = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Pasajero pasajero = new Pasajero(
                    rs.getInt("id_pasajero"),
                    rs.getString("dni"),
                    rs.getString("nombre"),
                    rs.getDate("fecha_nacimiento").toLocalDate(),
                    rs.getString("tipo_pasajero")
                );
                rs.close();
                stmt.close();
                return pasajero;
            }
            rs.close();
            stmt.close();
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding passenger by ID: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all passengers.
     */
    public static List<Pasajero> getAll() throws DatabaseException {
        List<Pasajero> pasajeros = new ArrayList<>();
        String query = "SELECT * FROM Pasajeros";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                Pasajero pasajero = new Pasajero(
                    rs.getInt("id_pasajero"),
                    rs.getString("dni"),
                    rs.getString("nombre"),
                    rs.getDate("fecha_nacimiento").toLocalDate(),
                    rs.getString("tipo_pasajero")
                );
                pasajeros.add(pasajero);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all passengers: " + e.getMessage(), e);
        }
        return pasajeros;
    }
    
    /**
     * Insert a new passenger into the database.
     * Returns the generated ID.
     */
    public static int insert(Pasajero pasajero) throws DatabaseException {
        String query = "INSERT INTO Pasajeros (dni, nombre, fecha_nacimiento, tipo_pasajero) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, pasajero.getDni());
            stmt.setString(2, pasajero.getNombre());
            stmt.setDate(3, java.sql.Date.valueOf(pasajero.getFechaNacimiento()));
            stmt.setString(4, pasajero.getTipoPasajero());
            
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
            throw new DatabaseException("Error inserting passenger: " + e.getMessage(), e);
        }
    }
    
    /**
     * Update an existing passenger.
     */
    public static boolean update(Pasajero pasajero) throws DatabaseException {
        String query = "UPDATE Pasajeros SET dni = ?, nombre = ?, fecha_nacimiento = ?, tipo_pasajero = ? WHERE id_pasajero = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, pasajero.getDni());
            stmt.setString(2, pasajero.getNombre());
            stmt.setDate(3, java.sql.Date.valueOf(pasajero.getFechaNacimiento()));
            stmt.setString(4, pasajero.getTipoPasajero());
            stmt.setInt(5, pasajero.getId());
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating passenger: " + e.getMessage(), e);
        }
    }
    
    /**
     * Delete a passenger by ID.
     */
    public static boolean delete(int id) throws DatabaseException {
        String query = "DELETE FROM Pasajeros WHERE id_pasajero = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting passenger: " + e.getMessage(), e);
        }
    }
}
