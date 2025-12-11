package com.javatravel.ui;

import com.javatravel.dao.*;
import com.javatravel.model.*;
import com.javatravel.service.PricingService;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;

/**
 * PassengerFormPanel: Collects passenger data and completes ticket purchase.
 * Features DNI auto-complete: if passenger exists in DB, auto-fill name/birthdate.
 * Calculates and displays final price with all rules applied.
 */
public class PassengerFormPanel extends JDialog {
    private Viaje viaje;
    private String seatNumber;
    private boolean isVIP;
    private double precioBase;
    private Ruta ruta;
    
    private JTextField txtDNI;
    private JTextField txtNombre;
    private JSpinner spnFechaNac;
    private JLabel lblPrecioFinal;
    private JButton btnComprar;
    
    private Pasajero pasajero;
    private Boleto createdBoleto;
    
    public PassengerFormPanel(Window owner, Viaje viaje, String seatNumber, boolean isVIP, double precioBase) {
        super(owner, "Registro de Pasajero - Asiento " + seatNumber, ModalityType.APPLICATION_MODAL);
        this.viaje = viaje;
        this.seatNumber = seatNumber;
        this.isVIP = isVIP;
        this.precioBase = precioBase;
        this.ruta = viaje.getRuta();
        
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(owner);
        setResizable(false);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(50, 100, 150));
        JLabel lblHeader = new JLabel("Asiento: " + seatNumber + " | Ruta: " + ruta);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 14));
        lblHeader.setForeground(Color.WHITE);
        headerPanel.add(lblHeader);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Datos del Pasajero"));
        
        // DNI field with auto-complete
        formPanel.add(new JLabel("DNI:"));
        JPanel dniPanel = new JPanel(new BorderLayout());
        txtDNI = new JTextField(11);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> searchPassenger());
        dniPanel.add(txtDNI, BorderLayout.CENTER);
        dniPanel.add(btnBuscar, BorderLayout.EAST);
        formPanel.add(dniPanel);
        
        // Name field
        formPanel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        formPanel.add(txtNombre);
        
        // Birthdate field
        formPanel.add(new JLabel("Fecha Nacimiento:"));
        spnFechaNac = new JSpinner(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spnFechaNac, "yyyy-MM-dd");
        spnFechaNac.setEditor(editor);
        formPanel.add(spnFechaNac);
        
        // Price info
        formPanel.add(new JLabel("Precio Final:"));
        lblPrecioFinal = new JLabel("S/. 0.00");
        lblPrecioFinal.setFont(new Font("Arial", Font.BOLD, 14));
        lblPrecioFinal.setForeground(new Color(0, 150, 0));
        formPanel.add(lblPrecioFinal);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Details panel
        JPanel detailsPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Detalles"));
        detailsPanel.add(new JLabel("Precio Base:"));
        detailsPanel.add(new JLabel(String.format("S/. %.2f", precioBase)));
        detailsPanel.add(new JLabel("Tipo Asiento:"));
        detailsPanel.add(new JLabel(isVIP ? "VIP (+20%)" : "Normal"));
        detailsPanel.add(new JLabel("Descuento Edad:"));
        detailsPanel.add(new JLabel("Si aplica (-20%)"));
        detailsPanel.add(new JLabel("Estado:"));
        detailsPanel.add(new JLabel("Programado"));
        mainPanel.add(detailsPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        btnComprar = new JButton("Comprar Pasaje");
        btnComprar.setFont(new Font("Arial", Font.BOLD, 12));
        btnComprar.setBackground(new Color(0, 150, 0));
        btnComprar.setForeground(Color.WHITE);
        btnComprar.setPreferredSize(new Dimension(150, 40));
        btnComprar.addActionListener(e -> comprarPasaje());
        buttonPanel.add(btnComprar);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void searchPassenger() {
        String dni = txtDNI.getText().trim();
        if (dni.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa un DNI", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Pasajero p = PasajeroDAO.findByDNI(dni);
            if (p != null) {
                this.pasajero = p;
                txtNombre.setText(p.getNombre());
                
                // Convert LocalDate to java.util.Date
                java.util.Date fecha = java.sql.Date.valueOf(p.getFechaNacimiento());
                spnFechaNac.setValue(fecha);
                
                updatePrecio();
                JOptionPane.showMessageDialog(this, "Pasajero encontrado: " + p.getNombre(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                pasajero = null;
                txtNombre.setText("");
                JOptionPane.showMessageDialog(this, "Pasajero no encontrado. Completa los datos para crear nuevo registro.", "Información", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updatePrecio() {
        if (pasajero != null) {
            double precioFinal = PricingService.calcularPrecio(precioBase, isVIP, pasajero);
            lblPrecioFinal.setText(String.format("S/. %.2f", precioFinal));
        } else {
            lblPrecioFinal.setText(String.format("S/. %.2f", precioBase * (isVIP ? 1.20 : 1.0)));
        }
    }
    
    private void comprarPasaje() {
        String dni = txtDNI.getText().trim();
        String nombre = txtNombre.getText().trim();
        
        if (dni.isEmpty() || nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Crear o buscar pasajero
            if (pasajero == null) {
                java.util.Date selectedDate = (java.util.Date) spnFechaNac.getValue();
                LocalDate fechaNac = selectedDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                
                pasajero = new Pasajero(dni, nombre, fechaNac, "Regular");
                int idPasajero = PasajeroDAO.insert(pasajero);
                pasajero.setId(idPasajero);
            }
            
            // Calcular precio final
            double precioFinal = PricingService.calcularPrecio(precioBase, isVIP, pasajero);
            
            // Crear boleto
            Boleto boleto = new Boleto(viaje.getId(), pasajero.getId(), seatNumber, precioFinal);
            boleto.setEsVIP(isVIP);
            
            // Guardar boleto
            int idBoleto = BoletoDAO.insert(boleto);
            boleto.setId(idBoleto);
            this.createdBoleto = boleto;
            
            // Actualizar Viaje (incrementar asientos_ocupados)
            viaje.setAsientosOcupados(viaje.getAsientosOcupados() + 1);
            ViajeDAO.update(viaje);
            
            // Mostrar confirmación
            String mensaje = String.format(
                "¡Pasaje comprado exitosamente!\\n\\n" +
                "Boleto #: %d\\n" +
                "Pasajero: %s\\n" +
                "Asiento: %s\\n" +
                "Precio: S/. %.2f\\n" +
                "Ruta: %s",
                idBoleto, pasajero.getNombre(), seatNumber, precioFinal, ruta
            );
            JOptionPane.showMessageDialog(this, mensaje, "Compra Exitosa", JOptionPane.INFORMATION_MESSAGE);
            
            this.dispose();
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Returns the Boleto created by this dialog, or null if none was created.
     */
    public Boleto getCreatedBoleto() {
        return createdBoleto;
    }
}
