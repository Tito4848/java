package com.javatravel.service;

import com.javatravel.model.Pasajero;

/**
 * PricingService: Centralized business logic for price calculation.
 * Applies all pricing rules: VIP surcharge (+20%), minor/elderly discount (-20%).
 * All pricing logic is code-driven (NOT database-driven).
 */
public class PricingService {
    
    /**
     * Calculate final price applying all business rules.
     * 
     * @param precioBase Base price from Ruta
     * @param esVIP True if seat is VIP (applies +20% surcharge)
     * @param pasajero Passenger object (to calculate age for discount)
     * @return Final price rounded to 2 decimal places
     */
    public static double calcularPrecio(double precioBase, boolean esVIP, Pasajero pasajero) {
        double precio = precioBase;
        
        // Apply VIP surcharge (+20%)
        if (esVIP) {
            precio *= 1.20;
        }
        
        // Apply age-based discount (-20% for minors and elderly)
        if (pasajero != null) {
            int edad = pasajero.calcularEdad();
            if (edad < 18 || edad > 60) {
                precio *= 0.80; // 20% discount
            }
        }
        
        // Round to 2 decimal places
        return Math.round(precio * 100.0) / 100.0;
    }
    
    /**
     * Calculate VIP surcharge amount.
     */
    public static double calcularSobrecargaVIP(double precioBase) {
        return precioBase * 0.20;
    }
    
    /**
     * Calculate discount amount for minors/elderly.
     */
    public static double calcularDescuentoEdad(double precioBase) {
        return precioBase * 0.20;
    }
}
