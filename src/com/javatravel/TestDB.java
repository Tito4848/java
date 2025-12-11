package com.javatravel;

import com.javatravel.dao.DatabaseConnection;
import com.javatravel.dao.DatabaseException;
import javax.swing.*;

public class TestDB {
    public static void main(String[] args) {
        try {
            // Test database connection
            System.out.println("Conectando a base de datos...");
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            System.out.println("✓ Conexión exitosa!");
            
            // Show message
            JOptionPane.showMessageDialog(null, 
                "Base de datos conectada correctamente!\n" +
                "JavaTravel está listo para usar.",
                "Éxito", 
                JOptionPane.INFORMATION_MESSAGE);
                
            System.out.println("✓ Test completado");
            System.exit(0);
            
        } catch (DatabaseException e) {
            System.out.println("✗ Error: " + e.getMessage());
            JOptionPane.showMessageDialog(null, 
                "Error al conectar:\n" + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
