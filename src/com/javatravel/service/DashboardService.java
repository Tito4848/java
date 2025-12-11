package com.javatravel.service;

import com.javatravel.dao.*;
import com.javatravel.model.Viaje;
import com.javatravel.model.Vehiculo;
import com.javatravel.model.Ruta;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DashboardService: Aggregates data for MainDashboard metrics.
 * Provides methods for daily revenue, next trips, and fleet statistics.
 */
public class DashboardService {
    
    /**
     * Get total revenue (all tickets sold).
     */
    public static double getTotalRevenue() throws DatabaseException {
        return BoletoDAO.getTotalRevenue();
    }
    
    /**
     * Get today's revenue.
     */
    public static double getTodayRevenue() throws DatabaseException {
        return BoletoDAO.getTodayRevenue();
    }
    
    /**
     * Get the next N trips from today.
     * Includes full trip details (Bus and Route info).
     */
    public static List<Viaje> getNextTrips(int limit) throws DatabaseException {
        List<Viaje> viajes = ViajeDAO.findNextTrips(limit);
        
        // Load related objects (Bus and Route)
        for (Viaje viaje : viajes) {
            viaje.setBus(BusDAO.findById(viaje.getIdBus()));
            viaje.setRuta(RutaDAO.findById(viaje.getIdRuta()));
        }
        
        return viajes;
    }
    
    /**
     * Get total number of buses in fleet.
     */
    public static int getTotalBuses() throws DatabaseException {
        return BusDAO.getAll().size();
    }
    
    /**
     * Get total number of seats in entire fleet.
     */
    public static int getTotalFleetCapacity() throws DatabaseException {
        int total = 0;
        for (Vehiculo bus : BusDAO.getAll()) {
            total += bus.getCapacidad();
        }
        return total;
    }
    
    /**
     * Get count of buses with low availability (< 5 seats free).
     */
    public static int getLowAvailabilityCount() throws DatabaseException {
        int count = 0;
        for (Viaje viaje : ViajeDAO.findNextTrips(100)) {
            if (viaje.getAsientosLibres() < 5 && viaje.getAsientosLibres() > 0) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Get average trip occupancy percentage.
     */
    public static double getAverageOccupancy() throws DatabaseException {
        List<Viaje> viajes = ViajeDAO.findNextTrips(100);
        if (viajes.isEmpty()) return 0;
        
        double totalOccupancy = 0;
        for (Viaje viaje : viajes) {
            Vehiculo bus = BusDAO.findById(viaje.getIdBus());
            if (bus != null) {
                totalOccupancy += (double) viaje.getAsientosOcupados() / bus.getCapacidad() * 100;
            }
        }
        
        return totalOccupancy / viajes.size();
    }
}
