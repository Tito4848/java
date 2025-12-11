package com.javatravel.dao;

import com.javatravel.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton DatabaseConnection class.
 * Manages JDBC connection to the database.
 * Load JDBC driver at startup; create and reuse connection throughout application lifecycle.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() throws DatabaseException {
        try {
            // Load JDBC driver based on configuration
            if (DatabaseConfig.DATABASE_TYPE.equalsIgnoreCase("MySQL")) {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } else if (DatabaseConfig.DATABASE_TYPE.equalsIgnoreCase("PostgreSQL")) {
                Class.forName("org.postgresql.Driver");
            } else if (DatabaseConfig.DATABASE_TYPE.equalsIgnoreCase("H2")) {
                Class.forName("org.h2.Driver");
            }
            
            // Establish connection
            String url;
            if (DatabaseConfig.DATABASE_TYPE.equalsIgnoreCase("H2")) {
                // H2 embebida: archivo en disco
                url = "jdbc:h2:./" + DatabaseConfig.DATABASE_NAME;
            } else {
                url = "jdbc:" + DatabaseConfig.DATABASE_TYPE.toLowerCase() + 
                        "://" + DatabaseConfig.HOST + 
                        ":" + DatabaseConfig.PORT + 
                        "/" + DatabaseConfig.DATABASE_NAME;
            }
            
            this.connection = DriverManager.getConnection(
                url,
                DatabaseConfig.USER,
                DatabaseConfig.PASSWORD
            );
            
            // Initialize H2 database on first run
            if (DatabaseConfig.DATABASE_TYPE.equalsIgnoreCase("H2")) {
                try {
                    DatabaseInitializer.initialize(this.connection);
                } catch (Exception e) {
                    System.out.println("⚠ Database initialization warning: " + e.getMessage());
                }
            }
            
            System.out.println("✓ Database connection established: " + url);
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("JDBC Driver not found: " + e.getMessage(), e);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to database: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get singleton instance of DatabaseConnection.
     */
    public static synchronized DatabaseConnection getInstance() throws DatabaseException {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Get the active connection.
     */
    public Connection getConnection() {
        return connection;
    }
    
    /**
     * Close the database connection (call on application shutdown).
     */
    public void close() throws DatabaseException {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("✓ Database connection closed");
            } catch (SQLException e) {
                throw new DatabaseException("Error closing database connection: " + e.getMessage(), e);
            }
        }
    }
}
