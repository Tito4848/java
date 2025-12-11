package com.javatravel.config;

/**
 * Database configuration constants.
 * Update these values to match your environment.
 */
public class DatabaseConfig {
    // Database type: "H2" (embebida, sin servidor), "MySQL" o "PostgreSQL"
    public static final String DATABASE_TYPE = "H2";
    
    // Connection parameters
    public static final String HOST = "localhost";
    public static final int PORT = 3306; // 5432 for PostgreSQL
    public static final String DATABASE_NAME = "javatravel";
    public static final String USER = "sa";
    public static final String PASSWORD = ""; // H2 no requiere contraseña
    
    // Para H2 embebida (archivo en disco):
    // jdbc:h2:./javatravel (crea archivo javatravel.mv.db)
    // Para H2 en memoria:
    // jdbc:h2:mem:javatravel
}
