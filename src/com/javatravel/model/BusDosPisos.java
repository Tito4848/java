package com.javatravel.model;

/**
 * Double-deck bus with two floors.
 * Floor 1 (Piso 1): VIP seats (20% of capacity with +20% price surcharge)
 * Floor 2 (Piso 2): Normal seats (80% of capacity with base price)
 */
public class BusDosPisos extends Vehiculo {
    
    public BusDosPisos() {
        super();
    }
    
    public BusDosPisos(String placa, String marca, int capacidad) {
        super(placa, marca, capacidad);
    }
    
    public BusDosPisos(int id, String placa, String marca, int capacidad) {
        super(id, placa, marca, capacidad);
    }
    
    @Override
    public String getTipo() {
        return "2Pisos";
    }
    
    /**
     * Calculate VIP seats as 20% of total capacity.
     * Rounded down if necessary.
     */
    @Override
    public int getAsientosVIP() {
        return (int) (getCapacidad() * 0.20);
    }
    
    @Override
    public String toString() {
        return "BusDosPisos{" + super.toString() + ", VIP=" + getAsientosVIP() + "}";
    }
}
