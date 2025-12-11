package com.javatravel.model;

import com.javatravel.model.interfaces.ICalculable;
import com.javatravel.service.PricingService;

/**
 * Represents a purchased ticket linking Pasajero + Viaje + specific seat.
 * Implements ICalculable to apply pricing rules (VIP +20%, minor/elderly -20%).
 */
public class Boleto implements ICalculable {
    private int id;
    private int idViaje;
    private int idPasajero;
    private String numAsiento;
    private double precioFinal;
    private String estado; // "Vendido", "Cancelado"
    private boolean esVIP;
    
    // References for convenience (not persisted)
    private Viaje viaje;
    private Pasajero pasajero;
    
    public Boleto() {
        this.estado = "Vendido";
    }
    
    public Boleto(int idViaje, int idPasajero, String numAsiento, double precioFinal) {
        this.idViaje = idViaje;
        this.idPasajero = idPasajero;
        this.numAsiento = numAsiento;
        this.precioFinal = precioFinal;
        this.estado = "Vendido";
    }
    
    public Boleto(int id, int idViaje, int idPasajero, String numAsiento, double precioFinal, String estado, boolean esVIP) {
        this.id = id;
        this.idViaje = idViaje;
        this.idPasajero = idPasajero;
        this.numAsiento = numAsiento;
        this.precioFinal = precioFinal;
        this.estado = estado;
        this.esVIP = esVIP;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getIdViaje() {
        return idViaje;
    }
    
    public void setIdViaje(int idViaje) {
        this.idViaje = idViaje;
    }
    
    public int getIdPasajero() {
        return idPasajero;
    }
    
    public void setIdPasajero(int idPasajero) {
        this.idPasajero = idPasajero;
    }
    
    public String getNumAsiento() {
        return numAsiento;
    }
    
    public void setNumAsiento(String numAsiento) {
        this.numAsiento = numAsiento;
    }
    
    public double getPrecioFinal() {
        return precioFinal;
    }
    
    public void setPrecioFinal(double precioFinal) {
        this.precioFinal = precioFinal;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public boolean isEsVIP() {
        return esVIP;
    }
    
    public void setEsVIP(boolean esVIP) {
        this.esVIP = esVIP;
    }
    
    public Viaje getViaje() {
        return viaje;
    }
    
    public void setViaje(Viaje viaje) {
        this.viaje = viaje;
    }
    
    public Pasajero getPasajero() {
        return pasajero;
    }
    
    public void setPasajero(Pasajero pasajero) {
        this.pasajero = pasajero;
    }
    
    /**
     * Apply pricing rules: VIP +20%, minor/elderly -20%.
     * Delegates to PricingService for business logic.
     */
    @Override
    public double calcularPrecioFinal(double precioBase) {
        return PricingService.calcularPrecio(precioBase, esVIP, pasajero);
    }
    
    @Override
    public String toString() {
        return "Boleto{" +
                "id=" + id +
                ", numAsiento='" + numAsiento + '\'' +
                ", precioFinal=" + String.format("%.2f", precioFinal) +
                ", esVIP=" + esVIP +
                ", estado='" + estado + '\'' +
                '}';
    }
}
