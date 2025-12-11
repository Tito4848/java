package com.javatravel.service;

import com.javatravel.dao.ViajeDAO;
import com.javatravel.dao.DatabaseException;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * ScheduleValidator: Checks for schedule conflicts before inserting new trips.
 * Prevents double-booking the same bus unit.
 * Must be called from ViajeDAO.insert() before persisting.
 */
public class ScheduleValidator {
    
    /**
     * Check if there's a scheduling conflict for a bus on a given date/time.
     * 
     * @param idBus Bus ID to check
     * @param fecha Trip date
     * @param horaInicio Start time
     * @param horaFin End time (start + estimated hours)
     * @return true if conflict exists, false if schedule is free
     */
    public static boolean hasConflict(int idBus, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) throws DatabaseException {
        return ViajeDAO.hasConflict(idBus, fecha, horaInicio, horaFin);
    }
    
    /**
     * Validate that a trip doesn't overlap with existing trips.
     * Called before persisting a Viaje.
     * 
     * @return String message if error occurs, null if valid
     */
    public static String validarViaje(int idBus, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        try {
            if (fecha.isBefore(LocalDate.now())) {
                return "La fecha del viaje no puede ser en el pasado";
            }
            
            if (horaFin.isBefore(horaInicio) || horaFin.equals(horaInicio)) {
                return "La hora de fin debe ser posterior a la hora de inicio";
            }
            
            if (hasConflict(idBus, fecha, horaInicio, horaFin)) {
                return "El bus ya tiene un viaje programado en este horario";
            }
            
            return null; // Valid
        } catch (DatabaseException e) {
            return "Error al validar el horario: " + e.getMessage();
        }
    }
}
