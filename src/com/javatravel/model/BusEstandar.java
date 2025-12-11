package com.javatravel.model;

/**
 * Standard bus with all seats as "Normal" (non-VIP).
 * Single floor abstraction: all seats are equivalent and have base pricing.
 */
public class BusEstandar extends Vehiculo {
    
    public BusEstandar() {
        super();
    }
    
    public BusEstandar(String placa, String marca, int capacidad) {
        super(placa, marca, capacidad);
    }
    
    public BusEstandar(int id, String placa, String marca, int capacidad) {
        super(id, placa, marca, capacidad);
    }
    
    @Override
    public String getTipo() {
        return "Standard";
    }
    
    @Override
    public int getAsientosVIP() {
        return 0; // No VIP seats in standard bus
    }
    
    @Override
    public String toString() {
        return "BusEstandar{" + super.toString() + "}";
    }
}
