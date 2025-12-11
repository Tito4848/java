package com.javatravel.dao;

import com.javatravel.model.Ruta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Ruta (route) entities.
 * Handles CRUD operations on the Rutas table.
 */
public class RutaDAO {
    
    /**
     * Find a route by ID.
     */
    public static Ruta findById(int id) throws DatabaseException {
        String query = "SELECT * FROM Rutas WHERE id_ruta = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Ruta ruta = new Ruta(
                    rs.getInt("id_ruta"),
                    rs.getString("origen"),
                    rs.getString("destino"),
                    rs.getDouble("precio_base"),
                    rs.getInt("horas_estimadas")
                );
                rs.close();
                stmt.close();
                return ruta;
            }
            rs.close();
            stmt.close();
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding route by ID: " + e.getMessage(), e);
        }
    }
    
    /**
     * Find all routes by origin.
     * Used in SearchPanel dropdown filtering.
     */
    public static List<String> findAllOrigins() throws DatabaseException {
        List<String> origins = new ArrayList<>();
        String query = "SELECT DISTINCT origen FROM Rutas ORDER BY origen";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                origins.add(rs.getString("origen"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding all origins: " + e.getMessage(), e);
        }
        return origins;
    }
    
    /**
     * Find all destinations for a given origin.
     */
    public static List<String> findDestinationsByOrigin(String origen) throws DatabaseException {
        List<String> destinations = new ArrayList<>();
        String query = "SELECT DISTINCT destino FROM Rutas WHERE origen = ? ORDER BY destino";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, origen);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                destinations.add(rs.getString("destino"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error finding destinations: " + e.getMessage(), e);
        }
        return destinations;
    }
    
    /**
     * Find route by origin and destination.
     */
    public static Ruta findByOriginDestination(String origen, String destino) throws DatabaseException {
        String query = "SELECT * FROM Rutas WHERE origen = ? AND destino = ? LIMIT 1";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, origen);
            stmt.setString(2, destino);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Ruta ruta = new Ruta(
                    rs.getInt("id_ruta"),
                    rs.getString("origen"),
                    rs.getString("destino"),
                    rs.getDouble("precio_base"),
                    rs.getInt("horas_estimadas")
                );
                rs.close();
                stmt.close();
                return ruta;
            }
            rs.close();
            stmt.close();
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding route by origin/destination: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all routes.
     */
    public static List<Ruta> getAll() throws DatabaseException {
        List<Ruta> rutas = new ArrayList<>();
        String query = "SELECT * FROM Rutas";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                Ruta ruta = new Ruta(
                    rs.getInt("id_ruta"),
                    rs.getString("origen"),
                    rs.getString("destino"),
                    rs.getDouble("precio_base"),
                    rs.getInt("horas_estimadas")
                );
                rutas.add(ruta);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving all routes: " + e.getMessage(), e);
        }
        return rutas;
    }
    
    /**
     * Insert a new route.
     */
    public static int insert(Ruta ruta) throws DatabaseException {
        String query = "INSERT INTO Rutas (origen, destino, precio_base, horas_estimadas) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, ruta.getOrigen());
            stmt.setString(2, ruta.getDestino());
            stmt.setDouble(3, ruta.getPrecioBase());
            stmt.setInt(4, ruta.getHorasEstimadas());
            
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
            throw new DatabaseException("Error inserting route: " + e.getMessage(), e);
        }
    }
    
    /**
     * Update an existing route.
     */
    public static boolean update(Ruta ruta) throws DatabaseException {
        String query = "UPDATE Rutas SET origen = ?, destino = ?, precio_base = ?, horas_estimadas = ? WHERE id_ruta = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, ruta.getOrigen());
            stmt.setString(2, ruta.getDestino());
            stmt.setDouble(3, ruta.getPrecioBase());
            stmt.setInt(4, ruta.getHorasEstimadas());
            stmt.setInt(5, ruta.getId());
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating route: " + e.getMessage(), e);
        }
    }
    
    /**
     * Delete a route by ID.
     */
    public static boolean delete(int id) throws DatabaseException {
        String query = "DELETE FROM Rutas WHERE id_ruta = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting route: " + e.getMessage(), e);
        }
    }
}
