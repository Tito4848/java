# JavaTravel - Copilot Instructions

## Project Overview
JavaTravel is a desktop ticketing system for inter-provincial bus transportation built with Java Swing. It manages bus fleets, routes, schedules, and ticket sales with visual seat selection and multi-tier pricing logic.

**Project Type**: Final assessment system demonstrating OOP, Database Persistence, Swing UI, Polymorphism, and Business Logic.

## Core Learning Objectives (Why This Architecture)
1. **Multi-level Polymorphism**: BusDosPisos/BusEstandar demonstrate inheritance complexity; pricing rules show interface-based behavior
2. **Complex Data Relationships**: Boleto ties Viaje↔Pasajero; Viaje ties Bus↔Ruta - enforces relational integrity
3. **Visual State Management**: GridLayout seats expose state pattern challenges (button color, DB sync, user feedback)
4. **Validation Boundaries**: Schedule conflicts + passenger uniqueness enforce business rules at model + database layers

## Architecture Overview

### Core Entity Relationships
```
Persona (abstract) ─── Pasajero
                   ├── Conductor (optional)
Vehiculo (abstract) ─── BusEstandar
                    ├── BusDosPisos (2 seat types: VIP + Normal)
Ruta ──── Viaje ──── Boleto ──── Pasajero
       (many-to-one)  (many-to-one) (foreign key)
```

### Key Database Tables
- **Buses**: id_bus, placa (unique), marca, tipo (inherited: Standard/2Pisos), capacidad
- **Rutas**: id_ruta, origen, destino, precio_base, horas_estimadas
- **Viajes**: id_viaje, fk_bus, fk_ruta, fecha, hora, estado
- **Pasajeros**: id_pasajero, dni (unique), nombre, fecha_nacimiento, tipo_pasajero
- **Boletos**: id_boleto, fk_viaje, fk_pasajero, num_asiento, precio_final, estado

Use foreign key constraints to prevent orphaned records. Include indexes on frequent query columns (dni, fecha, fk_viaje).

## Three System Modules (Implementation Sequence)

### Module A: Fleet & Route Administration (Back-office)
**Key Classes**: Vehiculo, BusEstandar, BusDosPisos | Ruta, Viaje | Database Layer (DAOs)

**Bus Hierarchy**:
```java
// Vehiculo.java (abstract)
abstract class Vehiculo {
  private String placa, marca;
  private int capacidad;
  abstract SeatLayout getSeatLayout();  // Each bus type returns different layout
  abstract int calcularAsientoVIP();    // BusDosPisos: 20% of capacity
}

// BusEstandar: All seats are Normal (single floor abstraction)
// BusDosPisos: getSeatLayout() returns P1(VIP 20%) + P2(Normal 80%)
```

**Routes & Schedule Validation**:
- Ruta stores origin, destination, base price, estimated hours
- Viaje links Bus + Ruta + Date/Time; must validate NO overlapping trips for same bus
- ScheduleValidator.isConflict(Bus, Date, StartTime, EndTime) queries Viajes table before inserting

### Module B: Ticket Sales (Visual Core)
**Key Classes**: SearchPanel, SeatSelectionFrame, PassengerFormPanel | Boleto persistence

**Visual Workflow**:
1. User selects Origen/Destino/Date in SearchPanel
2. JTable displays matching Viajes (columns: Time | Route | BusType | FreeSeats | BasePrice)
3. Double-click Viaje → SeatSelectionFrame opens
4. GridLayout renders seat matrix; colors: GREEN (free) / RED (sold) / YELLOW (selected)
5. User selects seat → PassengerFormPanel opens
6. DNI lookup auto-fills passenger data; confirm → Boleto persists + seat turns RED

### Module C: Invoicing & Business Logic
**Key Classes**: ICalculable interface, PricingService, Boleto

**Pricing Rules (Code-Driven, NOT in Database)**:
```
baseSeat = rutaPrecioBase
if (tipo_asiento == VIP) → precio *= 1.20  // +20%
if (pasajero.edad < 18 || pasajero.edad > 60) → precio *= 0.80  // -20% discount
return Math.round(precio * 100.0) / 100.0  // 2 decimal places
```

## Critical Design Patterns

### 1. Object-Oriented Abstractions & Polymorphism
- **Vehiculo (abstract class)**: Defines `getCapacidad()`, `getSeatLayout()`. Subclasses determine seat configuration:
  - `BusEstandar`: Single layout (all Normal seats)
  - `BusDosPisos`: Dual layout (Piso 1: VIP 20%, Piso 2: Normal 80%)
  - Each bus type overrides getSeatLayout() to return different SeatLayout object
- **Persona (abstract class)**: Parent of Pasajero; enables future Conductor extension
- **ICalculable interface**: Implement `calcularPrecioFinal(double precioBase)` in Boleto class
  - Apply rules: VIP +20%, minor/elderly -20%, standard normal
  - Rules are code-driven, NOT database-driven
  - Boleto.calcularPrecioFinal() calls PricingService.calcular()

### 2. Seat State Management & Visual-DB Sync
The seat selection screen uses a **GridLayout** button matrix representing physical bus layout. States are:
- **GREEN**: Available (ActionListener adds to cart)
- **RED**: Sold (disabled button, queries DB on load)
- **YELLOW**: Selected (temporary state during purchase)

**Critical Pattern**: After Boleto is persisted to DB, update button color to RED immediately. Before rendering, query BoletoDAO.getBoletos(viajeId) to set initial RED states. This ensures visual state matches DB state.

**GridLayout Calculation**:
```
capacity = 40 (example)
columns = 8
rows = capacity / columns = 5
panel.setLayout(new GridLayout(rows, columns, 5, 5));  // 5px gaps
```

Button naming convention: "A1", "A2", "B1"... or for BusDosPisos: "P1-V1", "P1-V2", "P2-N1"

### 3. Passenger Auto-Complete Logic
When entering DNI in the ticket form, query `SELECT * FROM Pasajeros WHERE dni = ?`. If found, auto-populate name/birthdate fields. This reduces data entry and ensures passenger uniqueness.

**Implementation Pattern**:
```
JTextField dniField = new JTextField(11);
dniField.addFocusListener(new FocusAdapter() {
  @Override public void focusLost(FocusEvent e) {
    Pasajero p = PasajeroDAO.findByDNI(dniField.getText());
    if (p != null) {
      nombreField.setText(p.getNombre());
      fechaNacField.setText(p.getFechaNacimiento().toString());
    }
  }
});
```

If passenger NOT found: Show validation error + require full data entry, then insert new Pasajero record.

### 4. Schedule Conflict Validation
Before inserting a new Viaje, check: 
```
SELECT * FROM Viajes 
WHERE fk_bus = ? 
AND fecha = ?
AND ((hora_salida BETWEEN ? AND ?) 
     OR (hora_llegada BETWEEN ? AND ?)
     OR (hora_salida <= ? AND hora_llegada >= ?))
```
Prevent double-booking the same bus unit. Implement in ScheduleValidator.isConflict() called from ViajeDAO.insert().

## UI Components & Layouts

### Main Dashboard (JFrame)
- **Sales Panel**: Total daily revenue (SUM(precio_final) WHERE DATE(fecha_compra) = TODAY)
- **Next 3 Buses**: SELECT TOP 3 * FROM Viajes WHERE fecha >= TODAY ORDER BY fecha, hora
  - Display: "Bus [placa] → [origen-destino] [hora] | [asientos_libres] seats free"
  - Alert (red highlight) if asientos_libres < 5
- **New Sale Button**: Opens SeatSelectionFrame
1. **SearchPanel**: Dropdowns for origen/destino + DatePicker
2. **ResultsTable (JTable)**: 
   - Columns: [Hora | Origen-Destino | Tipo_Bus | Asientos_Libres | Precio_Base]
   - Double-click or Select → opens SeatSelectionFrame
3. **SeatSelectionFrame (GridLayout)**: 
   - Create buttons dynamically based on `bus.getSeatLayout()`
   - Button naming: "A1", "A2", "B1" (row-col format) or "P1-V3", "P2-N15" (piso-type-num)
   - Implement StateListener to track selected seat(s)

### Search & Selection Flow
1. **SearchPanel**: Dropdowns for origen/destino + DatePicker
2. **ResultsTable (JTable)**: 
   - Columns: [Hora | Origen-Destino | Tipo_Bus | Asientos_Libres | Precio_Base]
   - Double-click or Select → opens SeatSelectionFrame
3. **SeatSelectionFrame (GridLayout)**: 
   - Create buttons dynamically based on `bus.getSeatLayout()`
   - Button naming: "A1", "A2", "B1" (row-col format) or "P1-V3", "P2-N15" (piso-type-num)
   - Implement StateListener to track selected seat(s)

### Passenger & Payment Form
- Auto-complete DNI field using ActionListener (on-blur or dedicated search button)
- Confirm seat selection → generate unique boleto record → update viaje.asientos_ocupados
- Display calcularPrecioFinal() result after type/discount rules applied

## Developer Workflows

### Build & Run
- **IDE**: IntelliJ IDEA or VS Code with Java Extension Pack
- **Database Setup**:
  1. Run `database.sql` script in your MySQL/PostgreSQL client
  2. Update `src/config/DatabaseConfig.java`: HOST, PORT, USER, PASSWORD, DATABASE_NAME
  3. Test connection via a simple DAO unit test before running GUI
- **Compile**: `javac -cp "lib/*:src" -d bin src/**/*.java` or use IDE build
- **Run Main**: `java -cp "bin:lib/*" com.javatravel.Main` or IDE Run button

### Testing Patterns
- **CRUD DAOs**: Use try-catch blocks; throw custom `DatabaseException` on connection/query failures
- **Validation**: Enforce business rules in model layer (e.g., BusDosPisos.validarAsiento())
- **GUI Testing**: Manually test seat grid rendering and button state transitions (not easily automated with Swing)

### Database Seeding
Insert test data in `database.sql`:
- 3-5 sample buses (mix of BusEstandar and BusDosPisos)
- 2-3 routes (e.g., Lima-Cusco, Arequipa-Puno)
- 5-10 sample trips spanning next 7 days
- 2-3 sample passengers with various age categories

```
src/
├── com/javatravel/
│   ├── Main.java (entry point, initializes dashboard)
│   ├── model/
│   │   ├── Persona.java (abstract)
│   │   ├── Pasajero.java
│   │   ├── Vehiculo.java (abstract)
│   │   ├── BusEstandar.java
│   │   ├── BusDosPisos.java
│   │   ├── Ruta.java
│   │   ├── Viaje.java
│   │   ├── Boleto.java
│   │   └── interfaces/ (ICalculable, IGuardable)
│   ├── dao/
│   │   ├── DatabaseConnection.java (singleton)
│   │   ├── PasajeroDAO.java
│   │   ├── BusDAO.java
│   │   ├── ViajeDAO.java
│   │   ├── BoletoDAO.java
│   │   └── DatabaseException.java (custom)
│   ├── service/
│   │   ├── PrecingService.java (implements ICalculable logic)
│   │   ├── ScheduleValidator.java (conflict checking)
│   │   └── DashboardService.java (aggregations)
│   ├── ui/
│   │   ├── MainDashboard.java (JFrame)
│   │   ├── SearchPanel.java
│   │   ├── SeatSelectionFrame.java (GridLayout + button matrix)
│   │   ├── PassengerFormPanel.java
│   │   └── DashboardPanel.java (sales, next buses)
│   └── config/
│       └── DatabaseConfig.java (connection parameters)
├── resources/
│   └── database.sql
└── lib/ (JDBC drivers: mysql-connector, postgresql, etc.)
```

## Common Pitfalls & Solutions

| Issue | Solution |
|-------|----------|
| Seat button grid doesn't match bus capacity | Pre-calculate grid dimensions: rows = capacity / cols (e.g., 40 seats → 5 rows × 8 cols) |
| Duplicate asiento numbers in BusDosPisos | Use piso + asiento_type + numero: "P1-V1" (Piso 1, VIP, #1) |
| Price calculation inconsistent | Centralize logic in PricingService; test with multiple passenger age scenarios |
| Schedule conflicts missed | Always query overlapping time ranges; use database constraints + application validation |
| Passenger data not persisting | Ensure DAO inserts/updates are committed; test auto-increment ID retrieval |
| Swing GUI thread blocking | Long DB queries should use SwingWorker or background thread; update UI on EDT |

## Integration Points

- **Database Driver**: Load JDBC driver in DatabaseConnection singleton at startup
- **Date/Time**: Use `java.time.LocalDate` for dates; convert to `java.sql.Date` for DB
- **Exceptions**: Catch SQLException, wrap in custom DatabaseException, propagate to UI (show JOptionPane error dialogs)
- **Currency**: Store prices as DECIMAL(10,2) in DB; display with 2 decimal places in UI

## Validation Rules (Enforce in Code)

1. **Pasajero.fechaNacimiento**: Cannot be today or future date
2. **Viaje.fecha**: Must be >= today
3. **Ruta.precioBase**: Must be > 0
4. **Boleto.numAsiento**: Must match bus layout and not already sold for this viaje
5. **DNI**: Should be unique per pasajero; prevent duplicates on insert

## Documentation Deliverables

- **UML Class Diagram**: Show abstract classes, interfaces, inheritance, composition (use Lucidchart/PlantUML)
- **ER Diagram**: Include all tables, PKs, FKs, data types (use MySQL Workbench or similar)
- **Installation Guide**: Step-by-step to update DatabaseConfig.java for any environment
- **JAR Packaging**: `jar cvfe JavaTravel.jar com.javatravel.Main -C bin .` (with classpath to lib/)
