package com.javatravel.dao;

import com.javatravel.model.Vehiculo;
import com.javatravel.model.BusEstandar;
import com.javatravel.model.BusDosPisos;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Vehiculo (bus) entities.
 * Handles polymorphic queries for BusEstandar and BusDosPisos.
 */
public class BusDAO {
    
    /**
     * Find a bus by ID and instantiate correct subclass based on tipo.
     */
    public static Vehiculo findById(int id) throws DatabaseException {
        String query = "SELECT * FROM Buses WHERE id_bus = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Vehiculo bus = instantiateBus(rs);
                rs.close();
                stmt.close();
                return bus;
            }
            rs.close();
            stmt.close();
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding bus by ID: " + e.getMessage(), e);
        }
    }
    
    /**
     * Find a bus by license plate (placa).
     */
    public static Vehiculo findByPlaca(String placa) throws DatabaseException {
        String query = "SELECT * FROM Buses WHERE placa = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, placa);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Vehiculo bus = instantiateBus(rs);
                rs.close();
                stmt.close();
                return bus;
            }
            rs.close();
            stmt.close();
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding bus by placa: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all buses.
     */
    public static List<Vehiculo> getAll() throws DatabaseException {
        List<Vehiculo> buses = new ArrayList<>();
        String query = "SELECT * FROM Buses";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                buses.add(instantiateBus(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all buses: " + e.getMessage(), e);
        }
        return buses;
    }
    
    /**
     * Insert a new bus into the database.
     */
    public static int insert(Vehiculo bus) throws DatabaseException {
        String query = "INSERT INTO Buses (placa, marca, tipo, capacidad) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, bus.getPlaca());
            stmt.setString(2, bus.getMarca());
            stmt.setString(3, bus.getTipo());
            stmt.setInt(4, bus.getCapacidad());
            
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
            throw new DatabaseException("Error inserting bus: " + e.getMessage(), e);
        }
    }
    
    /**
     * Update an existing bus.
     */
    public static boolean update(Vehiculo bus) throws DatabaseException {
        String query = "UPDATE Buses SET placa = ?, marca = ?, tipo = ?, capacidad = ? WHERE id_bus = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, bus.getPlaca());
            stmt.setString(2, bus.getMarca());
            stmt.setString(3, bus.getTipo());
            stmt.setInt(4, bus.getCapacidad());
            stmt.setInt(5, bus.getId());
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating bus: " + e.getMessage(), e);
        }
    }
    
    /**
     * Delete a bus by ID.
     */
    public static boolean delete(int id) throws DatabaseException {
        String query = "DELETE FROM Buses WHERE id_bus = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting bus: " + e.getMessage(), e);
        }
    }
    
    /**
     * Helper method to instantiate correct bus subclass based on tipo column.
     */
    private static Vehiculo instantiateBus(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_bus");
        String placa = rs.getString("placa");
        String marca = rs.getString("marca");
        String tipo = rs.getString("tipo");
        int capacidad = rs.getInt("capacidad");
        
        if ("2Pisos".equals(tipo)) {
            return new BusDosPisos(id, placa, marca, capacidad);
        } else {
            return new BusEstandar(id, placa, marca, capacidad);
        }
    }
}
