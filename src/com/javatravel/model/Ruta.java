package com.javatravel.model;

/**
 * Represents a route (destination pair) with base price and estimated duration.
 * Routes are assigned to Viajes (trips) by combining with a Bus and schedule.
 */
public class Ruta {
    private int id;
    private String origen;
    private String destino;
    private double precioBase;
    private int horasEstimadas;
    
    public Ruta() {
    }
    
    public Ruta(String origen, String destino, double precioBase, int horasEstimadas) {
        this.origen = origen;
        this.destino = destino;
        this.precioBase = precioBase;
        this.horasEstimadas = horasEstimadas;
    }
    
    public Ruta(int id, String origen, String destino, double precioBase, int horasEstimadas) {
        this.id = id;
        this.origen = origen;
        this.destino = destino;
        this.precioBase = precioBase;
        this.horasEstimadas = horasEstimadas;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getOrigen() {
        return origen;
    }
    
    public void setOrigen(String origen) {
        this.origen = origen;
    }
    
    public String getDestino() {
        return destino;
    }
    
    public void setDestino(String destino) {
        this.destino = destino;
    }
    
    public double getPrecioBase() {
        return precioBase;
    }
    
    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }
    
    public int getHorasEstimadas() {
        return horasEstimadas;
    }
    
    public void setHorasEstimadas(int horasEstimadas) {
        this.horasEstimadas = horasEstimadas;
    }
    
    @Override
    public String toString() {
        return origen + " → " + destino + " (S/." + String.format("%.2f", precioBase) + ")";
    }
}
