package com.javatravel.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents a specific trip: a Bus assigned to a Route at a specific date and time.
 * Links Bus + Ruta; manages trip state and available seat counts.
 */
public class Viaje {
    private int id;
    private int idBus;
    private int idRuta;
    private LocalDate fecha;
    private LocalTime hora;
    private String estado; // "Programado", "En curso", "Finalizado", "Cancelado"
    private int asientosOcupados;
    
    // References for convenience (not persisted)
    private Vehiculo bus;
    private Ruta ruta;
    
    public Viaje() {
        this.estado = "Programado";
        this.asientosOcupados = 0;
    }
    
    public Viaje(int idBus, int idRuta, LocalDate fecha, LocalTime hora) {
        this.idBus = idBus;
        this.idRuta = idRuta;
        this.fecha = fecha;
        this.hora = hora;
        this.estado = "Programado";
        this.asientosOcupados = 0;
    }
    
    public Viaje(int id, int idBus, int idRuta, LocalDate fecha, LocalTime hora, String estado, int asientosOcupados) {
        this.id = id;
        this.idBus = idBus;
        this.idRuta = idRuta;
        this.fecha = fecha;
        this.hora = hora;
        this.estado = estado;
        this.asientosOcupados = asientosOcupados;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getIdBus() {
        return idBus;
    }
    
    public void setIdBus(int idBus) {
        this.idBus = idBus;
    }
    
    public int getIdRuta() {
        return idRuta;
    }
    
    public void setIdRuta(int idRuta) {
        this.idRuta = idRuta;
    }
    
    public LocalDate getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
    
    public LocalTime getHora() {
        return hora;
    }
    
    public void setHora(LocalTime hora) {
        this.hora = hora;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public int getAsientosOcupados() {
        return asientosOcupados;
    }
    
    public void setAsientosOcupados(int asientosOcupados) {
        this.asientosOcupados = asientosOcupados;
    }
    
    public Vehiculo getBus() {
        return bus;
    }
    
    public void setBus(Vehiculo bus) {
        this.bus = bus;
    }
    
    public Ruta getRuta() {
        return ruta;
    }
    
    public void setRuta(Ruta ruta) {
        this.ruta = ruta;
    }
    
    /**
     * Get the number of available (free) seats for this trip.
     */
    public int getAsientosLibres() {
        if (bus == null) return 0;
        return bus.getCapacidad() - asientosOcupados;
    }
    
    @Override
    public String toString() {
        return "Viaje{" +
                "id=" + id +
                ", fecha=" + fecha +
                ", hora=" + hora +
                ", estado='" + estado + '\'' +
                ", asientosLibres=" + getAsientosLibres() +
                '}';
    }
}
