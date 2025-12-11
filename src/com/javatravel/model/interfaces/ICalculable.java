package com.javatravel.model.interfaces;

/**
 * Interface for calculating final prices applying business rules.
 * Implementations must handle VIP surcharge (+20%) and passenger discounts (minors/elderly -20%).
 */
public interface ICalculable {
    /**
     * Calculate the final price based on base price, seat type, and passenger details.
     * 
     * @param precioBase Base price from Ruta
     * @return Final price with all applicable rules applied
     */
    double calcularPrecioFinal(double precioBase);
}
