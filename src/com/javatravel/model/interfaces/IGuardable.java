package com.javatravel.model.interfaces;

/**
 * Interface for CRUD operations on persistent entities.
 * All entities that need database storage must implement this interface.
 */
public interface IGuardable {
    /**
     * Save the entity to the database (INSERT).
     * 
     * @return true if insertion succeeded, false otherwise
     */
    boolean guardar();
    
    /**
     * Update an existing entity in the database.
     * 
     * @return true if update succeeded, false otherwise
     */
    boolean actualizar();
    
    /**
     * Delete the entity from the database.
     * 
     * @return true if deletion succeeded, false otherwise
     */
    boolean eliminar();
}
