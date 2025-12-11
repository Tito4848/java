package com.javatravel.dao;

import java.sql.Connection;
import java.sql.Statement;

/**
 * Initializes H2 database schema and seed data on first run.
 */
public class DatabaseInitializer {
    public static void initialize(Connection conn) throws Exception {
        try (Statement stmt = conn.createStatement()) {
            // Drop existing tables
            try { stmt.execute("DROP TABLE IF EXISTS Boletos"); } catch (Exception e) {}
            try { stmt.execute("DROP TABLE IF EXISTS Viajes"); } catch (Exception e) {}
            try { stmt.execute("DROP TABLE IF EXISTS Rutas"); } catch (Exception e) {}
            try { stmt.execute("DROP TABLE IF EXISTS Buses"); } catch (Exception e) {}
            try { stmt.execute("DROP TABLE IF EXISTS Pasajeros"); } catch (Exception e) {}

            // Create Pasajeros table
            stmt.execute("CREATE TABLE IF NOT EXISTS Pasajeros (" +
                "id_pasajero INT PRIMARY KEY AUTO_INCREMENT," +
                "dni VARCHAR(11) NOT NULL UNIQUE," +
                "nombre VARCHAR(100) NOT NULL," +
                "fecha_nacimiento DATE NOT NULL," +
                "tipo_pasajero VARCHAR(50) DEFAULT 'Normal'" +
            ")");

            // Create Buses table
            stmt.execute("CREATE TABLE IF NOT EXISTS Buses (" +
                "id_bus INT PRIMARY KEY AUTO_INCREMENT," +
                "placa VARCHAR(20) NOT NULL UNIQUE," +
                "marca VARCHAR(50) NOT NULL," +
                "tipo VARCHAR(20) NOT NULL," +
                "capacidad INT NOT NULL" +
            ")");

            // Create Rutas table
            stmt.execute("CREATE TABLE IF NOT EXISTS Rutas (" +
                "id_ruta INT PRIMARY KEY AUTO_INCREMENT," +
                "origen VARCHAR(100) NOT NULL," +
                "destino VARCHAR(100) NOT NULL," +
                "precio_base DECIMAL(10,2) NOT NULL," +
                "horas_estimadas INT NOT NULL" +
            ")");

            // Create Viajes table
            stmt.execute("CREATE TABLE IF NOT EXISTS Viajes (" +
                "id_viaje INT PRIMARY KEY AUTO_INCREMENT," +
                "id_bus INT NOT NULL," +
                "id_ruta INT NOT NULL," +
                "fecha DATE NOT NULL," +
                "hora TIME NOT NULL," +
                "estado VARCHAR(50) DEFAULT 'Programado'," +
                "asientos_ocupados INT DEFAULT 0," +
                "FOREIGN KEY (id_bus) REFERENCES Buses(id_bus) ON DELETE RESTRICT," +
                "FOREIGN KEY (id_ruta) REFERENCES Rutas(id_ruta) ON DELETE RESTRICT" +
            ")");

            // Create Boletos table
            stmt.execute("CREATE TABLE IF NOT EXISTS Boletos (" +
                "id_boleto INT PRIMARY KEY AUTO_INCREMENT," +
                "id_viaje INT NOT NULL," +
                "id_pasajero INT NOT NULL," +
                "num_asiento VARCHAR(10) NOT NULL," +
                "precio_final DECIMAL(10,2) NOT NULL," +
                "estado VARCHAR(50) DEFAULT 'Vendido'," +
                "es_vip BOOLEAN DEFAULT FALSE," +
                "fecha_compra TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "UNIQUE(id_viaje, num_asiento)," +
                "FOREIGN KEY (id_viaje) REFERENCES Viajes(id_viaje)," +
                "FOREIGN KEY (id_pasajero) REFERENCES Pasajeros(id_pasajero)" +
            ")");

            // Create indexes
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_pasajero_dni ON Pasajeros(dni)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_bus_placa ON Buses(placa)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_ruta_origen_destino ON Rutas(origen, destino)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_viaje_bus_fecha ON Viajes(id_bus, fecha)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_boleto_viaje ON Boletos(id_viaje)");

            // Insert seed data
            insertSeedData(stmt);
            
            conn.commit();
        }
    }

    private static void insertSeedData(Statement stmt) throws Exception {
        // Pasajeros
        stmt.execute("INSERT INTO Pasajeros (dni, nombre, fecha_nacimiento, tipo_pasajero) VALUES ('12345678901', 'Juan Pérez', '1990-05-15', 'Normal')");
        stmt.execute("INSERT INTO Pasajeros (dni, nombre, fecha_nacimiento, tipo_pasajero) VALUES ('98765432109', 'María García', '1985-08-22', 'Normal')");
        stmt.execute("INSERT INTO Pasajeros (dni, nombre, fecha_nacimiento, tipo_pasajero) VALUES ('55555555555', 'Carlos López', '1995-12-10', 'Estudiante')");
        stmt.execute("INSERT INTO Pasajeros (dni, nombre, fecha_nacimiento, tipo_pasajero) VALUES ('44444444444', 'Ana Martínez', '2010-02-28', 'Menor')");
        stmt.execute("INSERT INTO Pasajeros (dni, nombre, fecha_nacimiento, tipo_pasajero) VALUES ('33333333333', 'Roberto Ramírez', '1950-07-05', 'Adulto Mayor')");

        // Buses
        stmt.execute("INSERT INTO Buses (placa, marca, tipo, capacidad) VALUES ('ABC-1234', 'Mercedes Benz', 'Standard', 40)");
        stmt.execute("INSERT INTO Buses (placa, marca, tipo, capacidad) VALUES ('XYZ-5678', 'Volvo', 'Standard', 40)");
        stmt.execute("INSERT INTO Buses (placa, marca, tipo, capacidad) VALUES ('MNO-9012', 'Scania', '2Pisos', 60)");
        stmt.execute("INSERT INTO Buses (placa, marca, tipo, capacidad) VALUES ('DEF-3456', 'Hino', 'Standard', 40)");
        stmt.execute("INSERT INTO Buses (placa, marca, tipo, capacidad) VALUES ('GHI-7890', 'Volvo', '2Pisos', 60)");

        // Rutas
        stmt.execute("INSERT INTO Rutas (origen, destino, precio_base, horas_estimadas) VALUES ('Lima', 'Cusco', 80.00, 10)");
        stmt.execute("INSERT INTO Rutas (origen, destino, precio_base, horas_estimadas) VALUES ('Lima', 'Arequipa', 60.00, 8)");
        stmt.execute("INSERT INTO Rutas (origen, destino, precio_base, horas_estimadas) VALUES ('Arequipa', 'Puno', 40.00, 5)");
        stmt.execute("INSERT INTO Rutas (origen, destino, precio_base, horas_estimadas) VALUES ('Lima', 'Trujillo', 45.00, 6)");
        stmt.execute("INSERT INTO Rutas (origen, destino, precio_base, horas_estimadas) VALUES ('Cusco', 'Puno', 35.00, 4)");

        // Viajes
        stmt.execute("INSERT INTO Viajes (id_bus, id_ruta, fecha, hora, estado, asientos_ocupados) VALUES (1, 1, '2025-12-12', '08:00:00', 'Programado', 15)");
        stmt.execute("INSERT INTO Viajes (id_bus, id_ruta, fecha, hora, estado, asientos_ocupados) VALUES (2, 2, '2025-12-12', '10:30:00', 'Programado', 8)");
        stmt.execute("INSERT INTO Viajes (id_bus, id_ruta, fecha, hora, estado, asientos_ocupados) VALUES (3, 3, '2025-12-12', '14:00:00', 'Programado', 20)");
        stmt.execute("INSERT INTO Viajes (id_bus, id_ruta, fecha, hora, estado, asientos_ocupados) VALUES (1, 4, '2025-12-13', '09:00:00', 'Programado', 0)");
        stmt.execute("INSERT INTO Viajes (id_bus, id_ruta, fecha, hora, estado, asientos_ocupados) VALUES (4, 1, '2025-12-13', '15:00:00', 'Programado', 5)");

        // Boletos (sample tickets)
        stmt.execute("INSERT INTO Boletos (id_viaje, id_pasajero, num_asiento, precio_final, es_vip, estado) VALUES (1, 1, 'A1', 96.00, FALSE, 'Vendido')");
        stmt.execute("INSERT INTO Boletos (id_viaje, id_pasajero, num_asiento, precio_final, es_vip, estado) VALUES (1, 2, 'A2', 96.00, FALSE, 'Vendido')");
        stmt.execute("INSERT INTO Boletos (id_viaje, id_pasajero, num_asiento, precio_final, es_vip, estado) VALUES (2, 3, 'B5', 48.00, FALSE, 'Vendido')");
        stmt.execute("INSERT INTO Boletos (id_viaje, id_pasajero, num_asiento, precio_final, es_vip, estado) VALUES (3, 4, 'P1-V1', 54.00, TRUE, 'Vendido')");
        stmt.execute("INSERT INTO Boletos (id_viaje, id_pasajero, num_asiento, precio_final, es_vip, estado) VALUES (3, 5, 'P2-N10', 32.00, FALSE, 'Vendido')");
    }
}
