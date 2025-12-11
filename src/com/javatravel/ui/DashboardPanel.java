package com.javatravel.ui;

import java.awt.*;
import javax.swing.*;

/**
 * DashboardPanel: Displays key metrics on MainDashboard.
 * Shows total daily revenue and next 3 buses with alerts.
 */
public class DashboardPanel extends JPanel {
    private JLabel lblTotalRevenue;
    private JLabel lblNextBuses;
    private JButton btnNewSale;
    
    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(240, 240, 240));
        
        // Header with title
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(50, 100, 150));
        JLabel title = new JLabel("JavaTravel - Sistema de Ventas de Pasajes");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);
        add(headerPanel, BorderLayout.NORTH);
        
        // Center panel with metrics
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.setBackground(new Color(240, 240, 240));
        
        // Revenue section
        JPanel revenuePanel = createSection("Ingresos del Día", Color.GREEN);
        lblTotalRevenue = new JLabel("S/. 0.00");
        lblTotalRevenue.setFont(new Font("Arial", Font.BOLD, 24));
        lblTotalRevenue.setForeground(Color.WHITE);
        revenuePanel.add(lblTotalRevenue);
        centerPanel.add(revenuePanel);
        
        // Next buses section
        JPanel busesPanel = createSection("Próximos Buses", Color.BLUE);
        lblNextBuses = new JLabel("<html>Cargando información...</html>");
        lblNextBuses.setFont(new Font("Arial", Font.PLAIN, 12));
        lblNextBuses.setForeground(Color.WHITE);
        busesPanel.add(lblNextBuses);
        centerPanel.add(busesPanel);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel with button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(240, 240, 240));
        btnNewSale = new JButton("Nueva Venta");
        btnNewSale.setFont(new Font("Arial", Font.BOLD, 14));
        btnNewSale.setBackground(new Color(50, 150, 50));
        btnNewSale.setForeground(Color.WHITE);
        btnNewSale.setPreferredSize(new Dimension(200, 40));
        bottomPanel.add(btnNewSale);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createSection(String title, Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(bgColor);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    public void updateRevenue(double amount) {
        lblTotalRevenue.setText(String.format("S/. %.2f", amount));
    }
    
    public void updateNextBuses(String info) {
        lblNextBuses.setText(info);
    }
    
    public JButton getNewSaleButton() {
        return btnNewSale;
    }
}
