package com.javatravel;

import com.javatravel.dao.DatabaseConnection;
import com.javatravel.dao.DatabaseException;
import com.javatravel.ui.MainDashboard;
import javax.swing.*;

/**
 * Main entry point for JavaTravel application.
 * Initializes database connection and launches MainDashboard.
 */
public class Main {
    
    public static void main(String[] args) {
        try {
            // Initialize database connection
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            System.out.println("✓ Aplicación iniciada correctamente");
            
            // Launch GUI on Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                MainDashboard dashboard = new MainDashboard();
                dashboard.setVisible(true);
            });
            
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(
                null,
                "Error al conectar a la base de datos:\n" + e.getMessage(),
                "Error de Conexión",
                JOptionPane.ERROR_MESSAGE
            );
            System.exit(1);
        }
    }
}
