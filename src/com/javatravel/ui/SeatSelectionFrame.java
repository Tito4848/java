package com.javatravel.ui;

import com.javatravel.dao.*;
import com.javatravel.model.*;
import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * SeatSelectionFrame: Core visual component for ticket sales.
 * Displays bus layout as GridLayout button matrix.
 * States: GREEN (free), RED (sold), YELLOW (selected).
 * After seat selection, opens PassengerFormPanel.
 */
public class SeatSelectionFrame extends JFrame {
    private Viaje viaje;
    private Vehiculo bus;
    private Ruta ruta;
    private JPanel seatPanel;
    private JButton selectedSeatButton;
    private String selectedSeatNumber;
    private boolean selectedSeatIsVIP;
    private List<Boleto> soldTickets;
    
    public SeatSelectionFrame(Viaje viaje) {
        this.viaje = viaje;
        this.bus = viaje.getBus();
        this.ruta = viaje.getRuta();
        
        setTitle("Selección de Asientos - " + ruta.getOrigen() + " a " + ruta.getDestino());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // Load sold tickets for this trip
        try {
            soldTickets = BoletoDAO.findByViaje(viaje.getId());
        } catch (DatabaseException e) {
            soldTickets = new java.util.ArrayList<>();
        }
        
        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(50, 100, 150));
        JLabel lblInfo = new JLabel("Viaje: " + ruta + " - Asientos libres: " + viaje.getAsientosLibres() + "/" + bus.getCapacidad());
        lblInfo.setFont(new Font("Arial", Font.BOLD, 14));
        lblInfo.setForeground(Color.WHITE);
        headerPanel.add(lblInfo);
        add(headerPanel, BorderLayout.NORTH);
        
        // Seat selection panel
        seatPanel = new JPanel();
        renderSeats();
        
        JScrollPane scrollPane = new JScrollPane(seatPanel);
        add(scrollPane, BorderLayout.CENTER);
        
        // Footer panel with legend and confirm button
        JPanel footerPanel = new JPanel(new BorderLayout(10, 10));
        footerPanel.setBackground(new Color(240, 240, 240));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Legend
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        legendPanel.setBackground(new Color(240, 240, 240));
        legendPanel.add(createColorLabel("Disponible", Color.GREEN));
        legendPanel.add(createColorLabel("Vendido", Color.RED));
        legendPanel.add(createColorLabel("Seleccionado", Color.YELLOW));
        if (bus instanceof BusDosPisos) {
            legendPanel.add(new JLabel("(VIP +20%)"));
        }
        footerPanel.add(legendPanel, BorderLayout.CENTER);
        
        // Confirm button
        JButton btnConfirm = new JButton("Confirmar Selección");
        btnConfirm.setFont(new Font("Arial", Font.BOLD, 12));
        btnConfirm.setBackground(new Color(50, 150, 50));
        btnConfirm.setForeground(Color.WHITE);
        btnConfirm.setPreferredSize(new Dimension(150, 40));
        btnConfirm.addActionListener(e -> confirmSeatSelection());
        footerPanel.add(btnConfirm, BorderLayout.EAST);
        
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private void renderSeats() {
        seatPanel.removeAll();
        
        int capacity = bus.getCapacidad();
        int cols = 8;
        int rows = (int) Math.ceil((double) capacity / cols);
        
        seatPanel.setLayout(new GridLayout(rows, cols, 5, 5));
        seatPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        seatPanel.setBackground(Color.WHITE);
        
        int vipCount = bus.getAsientosVIP();
        
        for (int i = 1; i <= capacity; i++) {
            String seatNumber;
            boolean isVIP = false;
            
            if (bus instanceof BusDosPisos) {
                // Piso 1 (VIP): P1-V1, P1-V2, ...
                // Piso 2 (Normal): P2-N1, P2-N2, ...
                if (i <= vipCount) {
                    seatNumber = "P1-V" + i;
                    isVIP = true;
                } else {
                    seatNumber = "P2-N" + (i - vipCount);
                }
            } else {
                // BusEstandar: A1, A2, B1, ...
                char row = (char) ('A' + (i - 1) / cols);
                int col = (i - 1) % cols + 1;
                seatNumber = "" + row + col;
            }
            
            JButton btnSeat = new JButton(seatNumber);
            btnSeat.setFont(new Font("Arial", Font.PLAIN, 10));
            final boolean isSeatVIP = isVIP;
            final String finalSeatNumber = seatNumber;
            
            // Check if seat is sold
            boolean isSold = soldTickets.stream().anyMatch(b -> b.getNumAsiento().equals(seatNumber));
            
            if (isSold) {
                btnSeat.setBackground(Color.RED);
                btnSeat.setForeground(Color.WHITE);
                btnSeat.setEnabled(false);
            } else {
                btnSeat.setBackground(Color.GREEN);
                btnSeat.setForeground(Color.BLACK);
                btnSeat.addActionListener(e -> selectSeat(btnSeat, finalSeatNumber, isSeatVIP));
            }
            
            seatPanel.add(btnSeat);
        }
        
        seatPanel.revalidate();
        seatPanel.repaint();
    }
    
    private void selectSeat(JButton button, String seatNumber, boolean isVIP) {
        // Deselect previous seat
        if (selectedSeatButton != null) {
            selectedSeatButton.setBackground(Color.GREEN);
        }
        
        // Select new seat
        selectedSeatButton = button;
        selectedSeatNumber = seatNumber;
        selectedSeatIsVIP = isVIP;
        button.setBackground(Color.YELLOW);
        
        JOptionPane.showMessageDialog(this, "Asiento " + seatNumber + " seleccionado", "Confirmación", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void confirmSeatSelection() {
        if (selectedSeatNumber == null) {
            JOptionPane.showMessageDialog(this, "Por favor selecciona un asiento", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Open passenger form as modal dialog
        PassengerFormPanel passengerForm = new PassengerFormPanel(this, viaje, selectedSeatNumber, selectedSeatIsVIP, ruta.getPrecioBase());
        passengerForm.setVisible(true);

        // After dialog closes, check if a boleto was created and refresh seat layout
        Boleto created = passengerForm.getCreatedBoleto();
        if (created != null) {
            try {
                // Reload sold tickets and update viaje occupancy
                soldTickets = BoletoDAO.findByViaje(viaje.getId());
                int soldCount = soldTickets.size();
                viaje.setAsientosOcupados(soldCount);
            } catch (DatabaseException e) {
                // ignore and keep current state
            }
            renderSeats();
            JOptionPane.showMessageDialog(this, "Compra registrada correctamente.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private JPanel createColorLabel(String text, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel colorBox = new JLabel();
        colorBox.setOpaque(true);
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(20, 20));
        panel.add(colorBox, BorderLayout.WEST);
        panel.add(new JLabel(text), BorderLayout.CENTER);
        return panel;
    }
}
