# JavaTravel - Sistema de Gestión de Transporte Interprovincial

## Descripción General
JavaTravel es un sistema de escritorio en Java (Swing) que gestiona la programación de itinerarios y la venta visual de pasajes para transporte interprovincial. Implementa arquitectura POO robusta, persistencia en base de datos relacional y manejo de excepciones.

## Requisitos Previos
- **Java**: JDK 11 o superior
- **MySQL**: 5.7+ o PostgreSQL 12+
- **IDE**: IntelliJ IDEA o VS Code con Java Extension Pack
- **JDBC Drivers**: Incluidos en la carpeta `lib/`

## Instalación Rápida

### 1. Preparar Base de Datos
```bash
# Abrir MySQL client o phpMyAdmin
# Ejecutar el script:
mysql -u root -p < resources/database.sql

# O copiar y pegar el contenido de resources/database.sql en tu cliente de MySQL
```

### 2. Configurar Conexión a Base de Datos
Editar `src/com/javatravel/config/DatabaseConfig.java`:

```java
public class DatabaseConfig {
    public static final String DATABASE_TYPE = "MySQL"; // o "PostgreSQL"
    public static final String HOST = "localhost";
    public static final int PORT = 3306; // 5432 para PostgreSQL
    public static final String DATABASE_NAME = "javatravel";
    public static final String USER = "root"; // Tu usuario MySQL
    public static final String PASSWORD = ""; // Tu contraseña
}
```

### 3. Compilar Proyecto
**Opción A: IntelliJ IDEA**
- Abrir proyecto: `File` → `Open` → seleccionar carpeta `java-proyecto-final`
- Build: `Build` → `Build Project` (Ctrl+F9)
- Run: Click verde `Run` o `Shift+F10`

**Opción B: VS Code con línea de comandos**
```bash
cd d:\java-proyecto-final
javac -cp "lib/*;src" -d bin src\**\*.java
```

### 4. Ejecutar Aplicación
**Opción A: IDE**
- Right-click en `com.javatravel.Main` → `Run 'Main'`

**Opción B: Línea de comandos**
```bash
java -cp "bin;lib/*" com.javatravel.Main
```

## Estructura de Carpetas

```
java-proyecto-final/
├── .github/
│   └── copilot-instructions.md (Guía para AI agents)
├── src/
│   └── com/javatravel/
│       ├── Main.java (Punto de entrada)
│       ├── model/
│       │   ├── Persona.java (abstracta)
│       │   ├── Pasajero.java
│       │   ├── Vehiculo.java (abstracta)
│       │   ├── BusEstandar.java
│       │   ├── BusDosPisos.java
│       │   ├── Ruta.java
│       │   ├── Viaje.java
│       │   ├── Boleto.java
│       │   └── interfaces/
│       │       ├── ICalculable.java
│       │       └── IGuardable.java
│       ├── dao/
│       │   ├── DatabaseConnection.java (Singleton)
│       │   ├── DatabaseException.java
│       │   ├── PasajeroDAO.java
│       │   ├── BusDAO.java
│       │   ├── RutaDAO.java
│       │   ├── ViajeDAO.java
│       │   └── BoletoDAO.java
│       ├── service/
│       │   ├── PricingService.java
│       │   ├── ScheduleValidator.java
│       │   └── DashboardService.java
│       ├── ui/
│       │   ├── MainDashboard.java
│       │   ├── DashboardPanel.java
│       │   ├── SearchPanel.java
│       │   ├── SeatSelectionFrame.java
│       │   └── PassengerFormPanel.java
│       └── config/
│           └── DatabaseConfig.java
├── resources/
│   └── database.sql (Script DDL + datos)
├── lib/
│   ├── mysql-connector-java-8.0.x.jar
│   └── postgresql-x.x.jar
├── bin/ (generado en compilación)
└── README.md (este archivo)
```

## Características Principales

### Módulo A: Administración de Flota y Rutas
- Gestión de buses con herencia (BusEstandar, BusDosPisos)
- Creación de rutas con precio base y duración estimada
- Programación de viajes con validación de conflictos de horario

### Módulo B: Venta de Pasajes (Core Visual)
- Búsqueda de viajes por origen, destino y fecha
- Visualización gráfica de asientos (GridLayout con botones)
- Estados de asientos: Verde (disponible), Rojo (vendido), Amarillo (seleccionado)
- Auto-complete de datos de pasajero por DNI

### Módulo C: Facturación y Lógica de Negocio
- Cálculo de tarifas con reglas: VIP +20%, menores/mayores -20%
- Persistencia de boletos en base de datos
- Dashboard con métricas de ventas en tiempo real

## Reglas de Negocio

### Precios
```
Precio Base = Precio de Ruta
Si Asiento VIP: Precio *= 1.20 (+20%)
Si Pasajero menor de 18 o mayor de 60: Precio *= 0.80 (-20%)
Resultado: Math.round(precio * 100.0) / 100.0
```

### Validaciones
1. **Pasajero**: DNI único, fecha de nacimiento válida (no futura)
2. **Viaje**: Fecha >= hoy, sin solapamiento con otros viajes del mismo bus
3. **Boleto**: Asiento no puede estar vendido dos veces, debe coincidir con layout del bus
4. **Ruta**: Precio base > 0, horas estimadas > 0

## Base de Datos

### Tablas Principales
- **Pasajeros**: DNI (unique), nombre, fecha_nacimiento, tipo_pasajero
- **Buses**: placa (unique), marca, tipo (Standard/2Pisos), capacidad
- **Rutas**: origen, destino, precio_base, horas_estimadas
- **Viajes**: id_bus (FK), id_ruta (FK), fecha, hora, estado, asientos_ocupados
- **Boletos**: id_viaje (FK), id_pasajero (FK), num_asiento, precio_final, es_vip, fecha_compra

### Índices
- `Pasajeros.dni`
- `Buses.placa`
- `Viajes.id_bus, fecha`
- `Boletos.id_viaje, fecha_compra`

## Flujo de Uso

1. **Inicio**: Dashboard muestra ventas del día y próximos 3 buses
2. **Nueva Venta**: 
   - Seleccionar origen, destino, fecha
   - Ver tabla de viajes disponibles
   - Double-click para abrir selección de asientos
3. **Selección de Asientos**: Matriz visual de botones (colores GREEN/RED/YELLOW)
4. **Datos Pasajero**: 
   - Ingresar DNI → búsqueda automática
   - Si no existe, completar datos
   - Ver precio final con descuentos aplicados
5. **Confirmación**: Guardar boleto, actualizar base de datos, mostrar recibo

## Solución de Problemas

| Problema | Solución |
|----------|----------|
| "JDBC Driver not found" | Descargar `mysql-connector-java-x.x.jar` y colocarlo en `lib/` |
| "Connection refused" | Verificar que MySQL esté ejecutándose y credenciales en DatabaseConfig.java |
| Asientos no cargan | Ejecutar `database.sql` completo; verificar tabla Boletos |
| Error "duplicate entry" para DNI | DNI ya existe en base de datos; usar otro o buscar existente |
| Aplicación lenta | Verificar índices en base de datos; usar `EXPLAIN` para analizar queries |

## Compilación y Empaquetado JAR

```bash
# Compilar
javac -cp "lib/*;src" -d bin src\**\*.java

# Crear JAR ejecutable
jar cvfe JavaTravel.jar com.javatravel.Main -C bin com
jar uf JavaTravel.jar -C resources .

# Ejecutar JAR
java -cp "JavaTravel.jar;lib/*" com.javatravel.Main
```

## Datos de Prueba

Después de ejecutar `database.sql`, el sistema incluye:
- 5 pasajeros de prueba
- 5 buses (mezcla de Standard y 2Pisos)
- 5 rutas (Lima-Cusco, Lima-Arequipa, etc.)
- 9 viajes programados para esta semana
- 10 boletos vendidos con histórico

Para agregar más datos, editar `database.sql` en sección SEED DATA.

## Patrones de Diseño Utilizados

1. **Singleton**: DatabaseConnection para una sola conexión a BD
2. **Abstract Classes**: Persona, Vehiculo para herencia
3. **Interfaces**: ICalculable, IGuardable para comportamientos comunes
4. **DAO Pattern**: Separación de acceso a datos
5. **MVC (parcial)**: Separación UI, lógica, persistencia
6. **Factory**: Instantiación polimórfica de buses en BusDAO

## Configuración de IDE

### IntelliJ IDEA
1. `File` → `Project Structure` → `SDKs` → Seleccionar JDK 11+
2. `File` → `Project Structure` → `Libraries` → Agregar `lib/mysql-connector-java-x.x.jar`
3. Mark `src/` as `Sources Root`
4. Mark `resources/` as `Resources Root`

### VS Code
Instalar extensiones:
- `Extension Pack for Java` (Microsoft)
- `MySQL` (cweijan)

Crear `.vscode/launch.json`:
```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "name": "JavaTravel",
            "type": "java",
            "name": "Launch Main",
            "request": "launch",
            "mainClass": "com.javatravel.Main",
            "projectName": "java-proyecto-final",
            "cwd": "${workspaceFolder}"
        }
    ]
}
```

## Documentación Adicional

- **UML Class Diagram**: Ver archivo `docs/class-diagram.xml` (PlantUML)
- **ER Diagram**: Ver archivo `docs/er-diagram.xml` (MySQL Workbench)
- **Copilot Instructions**: Ver `.github/copilot-instructions.md`

## Licencia
Proyecto educativo - Uso libre con reconocimiento.

## Contacto / Soporte
Para problemas de compilación o consultas sobre la arquitectura, consultar `.github/copilot-instructions.md`.

---
**Última actualización**: Diciembre 2025
#   w e b - c l i n i c a  
 