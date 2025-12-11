package com.javatravel.ui;

import com.javatravel.dao.*;
import com.javatravel.model.Vehiculo;
import com.javatravel.model.Viaje;
import com.javatravel.service.DashboardService;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.*;

/**
 * MainDashboard: Main application window.
 * Displays sales metrics, next 3 buses, and access to new sales.
 * Refreshes every 30 seconds.
 */
public class MainDashboard extends JFrame {
    private DashboardPanel dashboardPanel;
    private SearchPanel searchPanel;
    private JTabbedPane tabbedPane;
    
    public MainDashboard() {
        setTitle("JavaTravel - Sistema de Ventas de Pasajes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        initComponents();
        startRefreshTimer();
        refreshDashboard();
    }
    
    private void initComponents() {
        // Create tabbed interface
        tabbedPane = new JTabbedPane();
        
        // Dashboard tab
        dashboardPanel = new DashboardPanel();
        dashboardPanel.getNewSaleButton().addActionListener(e -> switchToSearch());
        tabbedPane.addTab("Dashboard", dashboardPanel);
        
        // Search/Sales tab
        searchPanel = new SearchPanel();
        searchPanel.getSearchButton().addActionListener(e -> searchPanel.searchTrips());
        tabbedPane.addTab("Vender Pasajes", searchPanel);
        
        add(tabbedPane);
    }
    
    private void switchToSearch() {
        tabbedPane.setSelectedIndex(1);
    }
    
    private void refreshDashboard() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    double todayRevenue = DashboardService.getTodayRevenue();
                    dashboardPanel.updateRevenue(todayRevenue);
                    
                    List<Viaje> nextTrips = DashboardService.getNextTrips(3);
                    StringBuilder tripsInfo = new StringBuilder("<html>");
                    for (int i = 0; i < nextTrips.size(); i++) {
                        Viaje viaje = nextTrips.get(i);
                        Vehiculo bus = BusDAO.findById(viaje.getIdBus());
                        if (bus != null) {
                            viaje.setBus(bus);
                            String color = viaje.getAsientosLibres() < 5 ? "red" : "black";
                            tripsInfo.append("<font color='").append(color).append("'>")
                                    .append(i + 1).append(". ").append(bus.getPlaca())
                                    .append(" → ").append(viaje.getRuta()).append(" ")
                                    .append(viaje.getHora()).append(" | ")
                                    .append(viaje.getAsientosLibres()).append(" asientos libres")
                                    .append("</font><br>");
                        }
                    }
                    tripsInfo.append("</html>");
                    dashboardPanel.updateNextBuses(tripsInfo.toString());
                } catch (DatabaseException e) {
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }
    
    private void startRefreshTimer() {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> refreshDashboard());
            }
        }, 30000, 30000); // Refresh every 30 seconds
    }
}
