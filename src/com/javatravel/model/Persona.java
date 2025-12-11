package com.javatravel.model;

import java.time.LocalDate;

/**
 * Abstract base class for all people in the system.
 * Provides common attributes and methods for Pasajero and potentially Conductor.
 */
public abstract class Persona {
    private int id;
    private String dni;
    private String nombre;
    private LocalDate fechaNacimiento;
    
    public Persona() {
    }
    
    public Persona(String dni, String nombre, LocalDate fechaNacimiento) {
        this.dni = dni;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
    }
    
    public Persona(int id, String dni, String nombre, LocalDate fechaNacimiento) {
        this.id = id;
        this.dni = dni;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getDni() {
        return dni;
    }
    
    public void setDni(String dni) {
        this.dni = dni;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }
    
    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }
    
    /**
     * Calculate passenger age based on birth date.
     */
    public int calcularEdad() {
        return LocalDate.now().getYear() - fechaNacimiento.getYear();
    }
    
    @Override
    public String toString() {
        return "Persona{" +
                "id=" + id +
                ", dni='" + dni + '\'' +
                ", nombre='" + nombre + '\'' +
                ", fechaNacimiento=" + fechaNacimiento +
                '}';
    }
}
