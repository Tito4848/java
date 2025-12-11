package com.javatravel.ui;

import com.javatravel.dao.*;
import com.javatravel.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;

/**
 * SearchPanel: Main search interface for customers.
 * Allows selection of Origin, Destination, and Date.
 * Displays matching trips in a JTable.
 * Double-click a trip to open SeatSelectionFrame.
 */
public class SearchPanel extends JPanel {
    private JComboBox<String> cmbOrigen;
    private JComboBox<String> cmbDestino;
    private JSpinner spnFecha;
    private JButton btnBuscar;
    private JTable tblViajes;
    private DefaultTableModel tableModel;
    private Viaje selectedViaje;
    
    public SearchPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Search criteria panel
        JPanel searchPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Buscar Viajes"));
        
        searchPanel.add(new JLabel("Origen:"));
        cmbOrigen = new JComboBox<>();
        loadOrigens();
        cmbOrigen.addActionListener(e -> loadDestinations());
        searchPanel.add(cmbOrigen);
        
        searchPanel.add(new JLabel("Destino:"));
        cmbDestino = new JComboBox<>();
        searchPanel.add(cmbDestino);
        
        searchPanel.add(new JLabel("Fecha:"));
        spnFecha = new JSpinner(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spnFecha, "yyyy-MM-dd");
        spnFecha.setEditor(editor);
        searchPanel.add(spnFecha);
        
        btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(new Color(50, 150, 50));
        btnBuscar.setForeground(Color.WHITE);
        searchPanel.add(btnBuscar);
        
        add(searchPanel, BorderLayout.NORTH);
        
        // Results table
        String[] columns = {"Hora", "Origen-Destino", "Tipo Bus", "Asientos Libres", "Precio Base"};
        tableModel = new DefaultTableModel(null, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblViajes = new JTable(tableModel);
        tblViajes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblViajes.setRowHeight(25);
        
        // Double-click listener for seat selection
        tblViajes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tblViajes.getSelectedRow();
                    if (row >= 0) {
                        openSeatSelection();
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tblViajes);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadOrigens() {
        try {
            List<String> origins = RutaDAO.findAllOrigins();
            cmbOrigen.removeAllItems();
            for (String origen : origins) {
                cmbOrigen.addItem(origen);
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar orígenes: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadDestinations() {
        try {
            String origen = (String) cmbOrigen.getSelectedItem();
            if (origen != null) {
                List<String> destinations = RutaDAO.findDestinationsByOrigin(origen);
                cmbDestino.removeAllItems();
                for (String destino : destinations) {
                    cmbDestino.addItem(destino);
                }
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar destinos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void searchTrips() {
        try {
            String origen = (String) cmbOrigen.getSelectedItem();
            String destino = (String) cmbDestino.getSelectedItem();
            
            if (origen == null || destino == null) {
                JOptionPane.showMessageDialog(this, "Por favor selecciona origen y destino", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            Ruta ruta = RutaDAO.findByOriginDestination(origen, destino);
            if (ruta == null) {
                JOptionPane.showMessageDialog(this, "No existe ruta para esta combinación", "No encontrado", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            java.util.Date selectedDate = (java.util.Date) spnFecha.getValue();
            LocalDate fecha = selectedDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            
            List<Viaje> viajes = ViajeDAO.findByRouteAndDate(ruta.getId(), fecha);
            
            tableModel.setRowCount(0);
            for (Viaje viaje : viajes) {
                Vehiculo bus = BusDAO.findById(viaje.getIdBus());
                viaje.setBus(bus);
                
                Object[] row = {
                    viaje.getHora(),
                    origen + " → " + destino,
                    bus.getTipo(),
                    viaje.getAsientosLibres(),
                    String.format("S/. %.2f", ruta.getPrecioBase())
                };
                tableModel.addRow(row);
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Error al buscar viajes: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openSeatSelection() {
        int row = tblViajes.getSelectedRow();
        if (row >= 0) {
            try {
                String origen = (String) cmbOrigen.getSelectedItem();
                String destino = (String) cmbDestino.getSelectedItem();
                Ruta ruta = RutaDAO.findByOriginDestination(origen, destino);
                
                java.util.Date selectedDate = (java.util.Date) spnFecha.getValue();
                LocalDate fecha = selectedDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                
                List<Viaje> viajes = ViajeDAO.findByRouteAndDate(ruta.getId(), fecha);
                if (row < viajes.size()) {
                    Viaje viaje = viajes.get(row);
                    Vehiculo bus = BusDAO.findById(viaje.getIdBus());
                    viaje.setBus(bus);
                    viaje.setRuta(ruta);
                    
                    SeatSelectionFrame frame = new SeatSelectionFrame(viaje);
                    frame.setVisible(true);
                }
            } catch (DatabaseException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public JButton getSearchButton() {
        return btnBuscar;
    }
}
