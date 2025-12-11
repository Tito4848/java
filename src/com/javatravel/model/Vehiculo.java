package com.javatravel.model;

/**
 * Abstract base class for vehicles in the fleet.
 * Defines common attributes and abstract methods for seat layout calculation.
 */
public abstract class Vehiculo {
    private int id;
    private String placa;
    private String marca;
    private int capacidad;
    
    public Vehiculo() {
    }
    
    public Vehiculo(String placa, String marca, int capacidad) {
        this.placa = placa;
        this.marca = marca;
        this.capacidad = capacidad;
    }
    
    public Vehiculo(int id, String placa, String marca, int capacidad) {
        this.id = id;
        this.placa = placa;
        this.marca = marca;
        this.capacidad = capacidad;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getPlaca() {
        return placa;
    }
    
    public void setPlaca(String placa) {
        this.placa = placa;
    }
    
    public String getMarca() {
        return marca;
    }
    
    public void setMarca(String marca) {
        this.marca = marca;
    }
    
    public int getCapacidad() {
        return capacidad;
    }
    
    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }
    
    /**
     * Get the type of vehicle (Standard or 2Pisos).
     * Used for database discrimination and UI rendering.
     */
    public abstract String getTipo();
    
    /**
     * Get the number of VIP seats.
     * BusEstandar returns 0; BusDosPisos returns 20% of capacity.
     */
    public abstract int getAsientosVIP();
    
    /**
     * Get the number of normal seats.
     */
    public int getAsientosNormales() {
        return capacidad - getAsientosVIP();
    }
    
    @Override
    public String toString() {
        return "Vehiculo{" +
                "id=" + id +
                ", placa='" + placa + '\'' +
                ", marca='" + marca + '\'' +
                ", capacidad=" + capacidad +
                '}';
    }
}
