-- JavaTravel Database Script
-- Create database, tables, and seed data

-- Create database
CREATE DATABASE IF NOT EXISTS javatravel;
USE javatravel;

-- Drop existing tables
DROP TABLE IF EXISTS Boletos;
DROP TABLE IF EXISTS Viajes;
DROP TABLE IF EXISTS Rutas;
DROP TABLE IF EXISTS Buses;
DROP TABLE IF EXISTS Pasajeros;

-- Table: Pasajeros
CREATE TABLE Pasajeros (
    id_pasajero INT PRIMARY KEY AUTO_INCREMENT,
    dni VARCHAR(11) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    tipo_pasajero VARCHAR(50) DEFAULT 'Regular',
    INDEX idx_dni (dni),
    INDEX idx_fecha_nacimiento (fecha_nacimiento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: Buses
CREATE TABLE Buses (
    id_bus INT PRIMARY KEY AUTO_INCREMENT,
    placa VARCHAR(20) NOT NULL UNIQUE,
    marca VARCHAR(50) NOT NULL,
    tipo VARCHAR(20) NOT NULL,  -- 'Standard' or '2Pisos'
    capacidad INT NOT NULL,
    INDEX idx_placa (placa),
    INDEX idx_tipo (tipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: Rutas
CREATE TABLE Rutas (
    id_ruta INT PRIMARY KEY AUTO_INCREMENT,
    origen VARCHAR(100) NOT NULL,
    destino VARCHAR(100) NOT NULL,
    precio_base DECIMAL(10, 2) NOT NULL,
    horas_estimadas INT NOT NULL,
    INDEX idx_origen_destino (origen, destino)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: Viajes
CREATE TABLE Viajes (
    id_viaje INT PRIMARY KEY AUTO_INCREMENT,
    id_bus INT NOT NULL,
    id_ruta INT NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    estado VARCHAR(50) DEFAULT 'Programado',  -- 'Programado', 'En curso', 'Finalizado', 'Cancelado'
    asientos_ocupados INT DEFAULT 0,
    FOREIGN KEY (id_bus) REFERENCES Buses(id_bus) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (id_ruta) REFERENCES Rutas(id_ruta) ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_fecha (fecha),
    INDEX idx_bus_fecha (id_bus, fecha),
    INDEX idx_ruta_fecha (id_ruta, fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Table: Boletos
CREATE TABLE Boletos (
    id_boleto INT PRIMARY KEY AUTO_INCREMENT,
    id_viaje INT NOT NULL,
    id_pasajero INT NOT NULL,
    num_asiento VARCHAR(20) NOT NULL,
    precio_final DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(50) DEFAULT 'Vendido',  -- 'Vendido', 'Cancelado'
    es_vip BOOLEAN DEFAULT FALSE,
    fecha_compra TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_viaje) REFERENCES Viajes(id_viaje) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (id_pasajero) REFERENCES Pasajeros(id_pasajero) ON DELETE RESTRICT ON UPDATE CASCADE,
    UNIQUE KEY unique_seat (id_viaje, num_asiento),
    INDEX idx_viaje (id_viaje),
    INDEX idx_pasajero (id_pasajero),
    INDEX idx_fecha_compra (fecha_compra)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- SEED DATA

-- Insert test passengers
INSERT INTO Pasajeros (dni, nombre, fecha_nacimiento, tipo_pasajero) VALUES
('12345678', 'Juan Pérez', '1985-03-15', 'Regular'),
('87654321', 'María García', '1995-07-22', 'Regular'),
('11111111', 'Carlos López', '2005-11-10', 'Regular'),
('22222222', 'Ana Martínez', '1962-01-05', 'Regular'),
('33333333', 'Pedro Rodríguez', '1978-06-20', 'Regular');

-- Insert test routes
INSERT INTO Rutas (origen, destino, precio_base, horas_estimadas) VALUES
('Lima', 'Cusco', 85.00, 10),
('Lima', 'Arequipa', 70.00, 12),
('Arequipa', 'Puno', 45.00, 5),
('Cusco', 'Urubamba', 20.00, 2),
('Lima', 'Ica', 40.00, 3);

-- Insert test buses
INSERT INTO Buses (placa, marca, tipo, capacidad) VALUES
('AA-001', 'Scania', 'Standard', 40),
('BB-002', 'Volvo', '2Pisos', 50),
('CC-003', 'Mersedes', 'Standard', 45),
('DD-004', 'Scania', '2Pisos', 60),
('EE-005', 'Volvo', 'Standard', 40);

-- Insert test trips (for this week)
INSERT INTO Viajes (id_bus, id_ruta, fecha, hora, estado, asientos_ocupados) VALUES
-- Lima - Cusco
(1, 1, CURDATE() + INTERVAL 1 DAY, '08:00:00', 'Programado', 15),
(2, 1, CURDATE() + INTERVAL 1 DAY, '14:00:00', 'Programado', 25),
(1, 1, CURDATE() + INTERVAL 2 DAY, '08:00:00', 'Programado', 8),

-- Lima - Arequipa
(3, 2, CURDATE() + INTERVAL 1 DAY, '09:00:00', 'Programado', 20),
(4, 2, CURDATE() + INTERVAL 2 DAY, '20:00:00', 'Programado', 30),

-- Arequipa - Puno
(1, 3, CURDATE() + INTERVAL 3 DAY, '07:00:00', 'Programado', 12),
(5, 3, CURDATE() + INTERVAL 4 DAY, '15:00:00', 'Programado', 5),

-- Cusco - Urubamba
(2, 4, CURDATE() + INTERVAL 2 DAY, '10:00:00', 'Programado', 35),

-- Lima - Ica
(3, 5, CURDATE() + INTERVAL 1 DAY, '16:00:00', 'Programado', 18);

-- Insert some test tickets
INSERT INTO Boletos (id_viaje, id_pasajero, num_asiento, precio_final, estado, es_vip) VALUES
-- Trip 1: Lima-Cusco (Bus AA-001)
(1, 1, 'A1', 85.00, 'Vendido', FALSE),
(1, 2, 'A2', 102.00, 'Vendido', TRUE),
(1, 3, 'A3', 68.00, 'Vendido', FALSE),
(1, 4, 'B1', 68.00, 'Vendido', FALSE),
(1, 5, 'B2', 85.00, 'Vendido', FALSE),

-- Trip 2: Lima-Cusco (Bus BB-002, 2Pisos)
(2, 1, 'P1-V1', 102.00, 'Vendido', TRUE),
(2, 2, 'P1-V2', 102.00, 'Vendido', TRUE),
(2, 3, 'P2-N1', 85.00, 'Vendido', FALSE),

-- Trip 3: Lima-Arequipa (Bus CC-003)
(4, 1, 'A1', 70.00, 'Vendido', FALSE),
(4, 4, 'C1', 56.00, 'Vendido', FALSE);

-- Verify data
SELECT 'Pasajeros' AS tabla, COUNT(*) as cantidad FROM Pasajeros
UNION ALL
SELECT 'Buses', COUNT(*) FROM Buses
UNION ALL
SELECT 'Rutas', COUNT(*) FROM Rutas
UNION ALL
SELECT 'Viajes', COUNT(*) FROM Viajes
UNION ALL
SELECT 'Boletos', COUNT(*) FROM Boletos;

-- Show sample trips
SELECT 
    v.id_viaje,
    b.placa,
    r.origen,
    r.destino,
    v.fecha,
    v.hora,
    v.asientos_ocupados,
    (CASE 
        WHEN b.tipo = 'Standard' THEN b.capacidad
        WHEN b.tipo = '2Pisos' THEN b.capacidad
    END) - v.asientos_ocupados AS asientos_libres
FROM Viajes v
JOIN Buses b ON v.id_bus = b.id_bus
JOIN Rutas r ON v.id_ruta = r.id_ruta
WHERE v.fecha >= CURDATE()
ORDER BY v.fecha, v.hora;
