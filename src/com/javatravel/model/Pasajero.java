package com.javatravel.model;

import java.time.LocalDate;

/**
 * Concrete implementation of Persona representing a passenger (customer).
 * Passengers can purchase tickets and their data is auto-completed by DNI.
 */
public class Pasajero extends Persona {
    private String tipoPasajero; // ej. "Regular", "Estudiante", "VIP"
    
    public Pasajero() {
        super();
    }
    
    public Pasajero(String dni, String nombre, LocalDate fechaNacimiento) {
        super(dni, nombre, fechaNacimiento);
        this.tipoPasajero = "Regular";
    }
    
    public Pasajero(String dni, String nombre, LocalDate fechaNacimiento, String tipoPasajero) {
        super(dni, nombre, fechaNacimiento);
        this.tipoPasajero = tipoPasajero;
    }
    
    public Pasajero(int id, String dni, String nombre, LocalDate fechaNacimiento, String tipoPasajero) {
        super(id, dni, nombre, fechaNacimiento);
        this.tipoPasajero = tipoPasajero;
    }
    
    public String getTipoPasajero() {
        return tipoPasajero;
    }
    
    public void setTipoPasajero(String tipoPasajero) {
        this.tipoPasajero = tipoPasajero;
    }
    
    @Override
    public String toString() {
        return super.toString() + ", tipoPasajero='" + tipoPasajero + '\'';
    }
}
