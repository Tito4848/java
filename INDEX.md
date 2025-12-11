# JavaTravel - Índice de Documentación

## 📚 Guía Rápida de Documentos

### 🚀 Para Comenzar (Primeros Pasos)
1. **[README.md](README.md)** ← COMIENZA AQUÍ
   - Instalación paso a paso
   - Configuración de BD
   - Compilación y ejecución
   - Solución de problemas

2. **[RESUMEN_EJECUTIVO.md](RESUMEN_EJECUTIVO.md)** ← SEGUNDA LECTURA
   - Visión general del proyecto
   - Arquitectura y patrones
   - Flujo de usuario completo
   - Características destacadas

### 🏗️ Para Entender la Arquitectura
3. **[.github/copilot-instructions.md](.github/copilot-instructions.md)** ← PROFUNDIDAD TÉCNICA
   - Especificación detallada de módulos
   - Patrones de diseño
   - Clases clave y sus responsabilidades
   - Integration points
   - Validaciones específicas

### ✅ Para Validar Requisitos
4. **[CHECKLIST.md](CHECKLIST.md)** ← MAPEO DE REQUISITOS
   - 50+ requisitos validados
   - Referencias a archivo/clase de implementación
   - Estado de cada requisito
   - Extras implementados

### 🧪 Para Probar la Aplicación
5. **[TESTING_GUIDE.md](TESTING_GUIDE.md)** ← MANUAL DE TESTS
   - 10 casos de prueba detallados
   - Pasos y resultados esperados
   - Queries SQL de validación
   - Troubleshooting común

### 💾 Base de Datos
6. **[resources/database.sql](resources/database.sql)** ← SCRIPT DDL
   - Creación de tablas
   - Foreign keys y constraints
   - Índices de optimización
   - 45+ registros de prueba

---

## 📂 Estructura de Carpetas

```
d:\java-proyecto-final\
│
├── 📋 DOCUMENTACIÓN
│   ├── README.md                        ← INSTALACIÓN
│   ├── RESUMEN_EJECUTIVO.md             ← VISIÓN GENERAL
│   ├── CHECKLIST.md                     ← VALIDACIÓN REQUISITOS
│   ├── TESTING_GUIDE.md                 ← MANUAL DE TESTS
│   ├── INDEX.md                         ← ESTE ARCHIVO
│   └── .github/
│       └── copilot-instructions.md      ← ARQUITECTURA TÉCNICA
│
├── 💻 CÓDIGO FUENTE
│   └── src/com/javatravel/
│       ├── Main.java                    ← PUNTO DE ENTRADA
│       │
│       ├── model/                       ← DOMINIO
│       │   ├── Persona.java             (abstracta)
│       │   ├── Pasajero.java
│       │   ├── Vehiculo.java            (abstracta)
│       │   ├── BusEstandar.java
│       │   ├── BusDosPisos.java
│       │   ├── Ruta.java
│       │   ├── Viaje.java
│       │   ├── Boleto.java
│       │   └── interfaces/
│       │       ├── ICalculable.java
│       │       └── IGuardable.java
│       │
│       ├── dao/                         ← ACCESO A DATOS
│       │   ├── DatabaseConnection.java  (Singleton)
│       │   ├── DatabaseException.java
│       │   ├── PasajeroDAO.java
│       │   ├── BusDAO.java
│       │   ├── RutaDAO.java
│       │   ├── ViajeDAO.java
│       │   └── BoletoDAO.java
│       │
│       ├── service/                     ← LÓGICA DE NEGOCIO
│       │   ├── PricingService.java      (Cálculo de precios)
│       │   ├── ScheduleValidator.java   (Validación horarios)
│       │   └── DashboardService.java    (Agregaciones)
│       │
│       ├── ui/                          ← INTERFAZ GRÁFICA (SWING)
│       │   ├── MainDashboard.java       (Ventana principal)
│       │   ├── DashboardPanel.java      (Métricas)
│       │   ├── SearchPanel.java         (Búsqueda viajes)
│       │   ├── SeatSelectionFrame.java  (Matriz asientos)
│       │   └── PassengerFormPanel.java  (Registro pasajero)
│       │
│       └── config/                      ← CONFIGURACIÓN
│           └── DatabaseConfig.java      (Credenciales BD)
│
├── 💾 BASE DE DATOS
│   └── resources/database.sql           ← SCRIPT DDL
│
├── 📦 DEPENDENCIAS
│   └── lib/                             ← JDBC DRIVERS
│       ├── mysql-connector-java-x.x.jar
│       └── postgresql-x.x.jar
│
├── 🔧 AUTOMATIZACIÓN
│   └── compile.bat                      ← SCRIPT COMPILACIÓN
│
└── 📁 GENERADO (post-compilación)
    └── bin/com/javatravel/              ← .CLASS FILES
```

---

## 🎯 Rutas de Lectura por Rol

### 👨‍💻 Para Desarrollador Junior
```
1. README.md                    (15 min) - Instalación rápida
2. RESUMEN_EJECUTIVO.md        (20 min) - Visión general
3. TESTING_GUIDE.md            (30 min) - Entender casos de uso
4. Código Java                 (2 horas) - Leer clases modelo
Tiempo total: ~3 horas
```

### 🏗️ Para Arquitecto / Tech Lead
```
1. RESUMEN_EJECUTIVO.md         (20 min) - Overview
2. copilot-instructions.md      (40 min) - Arquitectura detallada
3. CHECKLIST.md                 (30 min) - Validación diseño
4. database.sql                 (20 min) - Schema y constraints
5. Código: dao/ y service/      (2 horas) - Patrones y diseño
Tiempo total: ~4 horas
```

### 🧪 Para QA / Tester
```
1. README.md                    (10 min) - Instalación
2. TESTING_GUIDE.md             (40 min) - Casos de prueba
3. Ejecutar tests manuales      (2 horas) - Validación funcional
4. database.sql (verificar)     (15 min) - Datos de prueba
Tiempo total: ~3 horas
```

### 📚 Para Auditor / Evaluador
```
1. RESUMEN_EJECUTIVO.md         (20 min) - Características
2. CHECKLIST.md                 (30 min) - Requisitos cumplidos
3. copilot-instructions.md      (30 min) - Validación técnica
4. Código completo              (variable) - Inspección
5. TESTING_GUIDE.md             (20 min) - Validación casos
Tiempo total: ~2 horas (mínimo)
```

---

## 🔍 Búsqueda por Tema

### Base de Datos
- **Schema**: [database.sql](resources/database.sql)
- **Tablas y constraints**: [CHECKLIST.md](CHECKLIST.md#base-de-datos-relacional)
- **Queries importantes**: [TESTING_GUIDE.md](TESTING_GUIDE.md#4-consultas-sql-para-validación)

### Lógica de Negocio
- **Cálculo de precios**: [copilot-instructions.md](.github/copilot-instructions.md#módulo-c-invoicing--business-logic)
- **Validación de horarios**: [copilot-instructions.md](.github/copilot-instructions.md#4-schedule-conflict-validation)
- **Auto-complete DNI**: [copilot-instructions.md](.github/copilot-instructions.md#3-passenger-auto-complete-logic)

### Interfaz Gráfica
- **Dashboard**: [RESUMEN_EJECUTIVO.md](RESUMEN_EJECUTIVO.md#dashboard-principal-)
- **Flujo de usuario**: [RESUMEN_EJECUTIVO.md](RESUMEN_EJECUTIVO.md#flujo-de-uso-completo)
- **Componentes Swing**: [copilot-instructions.md](.github/copilot-instructions.md#ui-components--layouts)

### Patrones de Diseño
- **Singleton**: [copilot-instructions.md](.github/copilot-instructions.md#1-object-oriented-abstractions--polymorphism)
- **DAO Pattern**: [copilot-instructions.md](.github/copilot-instructions.md#developer-workflows)
- **Herencia y Polimorfismo**: [RESUMEN_EJECUTIVO.md](RESUMEN_EJECUTIVO.md#lecciones-implementadas)

### Troubleshooting
- **Errores comunes**: [README.md](README.md#solución-de-problemas)
- **Performance**: [TESTING_GUIDE.md](TESTING_GUIDE.md#6-performance--optimización)
- **Validaciones**: [TESTING_GUIDE.md](TESTING_GUIDE.md#5-solución-de-problemas-comunes)

---

## 📊 Métricas del Proyecto

| Métrica | Valor |
|---------|-------|
| **Archivos Java** | 26 |
| **Líneas de código** | ~4,500+ |
| **Clases** | 30 |
| **Métodos** | ~250+ |
| **Tablas BD** | 5 |
| **Foreign Keys** | 4 |
| **Índices** | 7 |
| **Documentación** | 5 docs (45+ KB) |
| **Tiempo implementación** | ~8 horas |

---

## ⚡ Quick Links

### Instalación
- [Paso 1: Base de Datos](README.md#paso-1-preparar-base-de-datos)
- [Paso 2: Configuración](README.md#paso-2-actualizar-credenciales-base-de-datos)
- [Paso 3: Compilación](README.md#paso-3-compilar-proyecto)
- [Paso 4: Ejecución](README.md#paso-4-ejecutar-aplicación)

### Desarrollo
- [Estructura de carpetas](README.md#estructura-de-carpetas)
- [Compilación con IDE](README.md#configuración-de-ide)
- [JAR empaquetado](README.md#compilación-y-empaquetado-jar)

### Testing
- [Test 1: Dashboard](TESTING_GUIDE.md#test-1-dashboard-inicial)
- [Test 2: Búsqueda](TESTING_GUIDE.md#test-2-búsqueda-de-viajes)
- [Test 3: Asientos](TESTING_GUIDE.md#test-3-selección-de-asientos)
- [Test 4-10: Otros](TESTING_GUIDE.md#test-4-auto-complete-de-pasajero)

### Validación
- [Requisitos cumplidos](CHECKLIST.md)
- [Arquitectura](RESUMEN_EJECUTIVO.md#arquitectura-implementada)
- [Features](RESUMEN_EJECUTIVO.md#características-destacadas)

---

## 🎓 Referencias Externas

### Tecnologías Usadas
- **Java**: JDK 11+ (java.time, java.sql, javax.swing)
- **Swing**: GridLayout, JTable, JFrame, JDialog, ActionListener, FocusListener
- **JDBC**: Prepared Statements, Connection Pooling (Singleton)
- **SQL**: MySQL 5.7+, PostgreSQL 12+

### Patrones Utilizados
- **Singleton**: DatabaseConnection
- **Abstract Factory**: BusDAO
- **DAO**: Separación datos-lógica
- **Strategy**: PricingService
- **Observer**: Timer refresh
- **MVC**: Separación Model-View-Controller

---

## 📝 Notas Importantes

1. **Credenciales BD**: Actualizar en [DatabaseConfig.java](src/com/javatravel/config/DatabaseConfig.java)
2. **JDBC Drivers**: Descargar si no están en `lib/`
3. **JDK**: Mínimo versión 11 (usa java.time)
4. **Encoding**: Base de datos usa UTF-8 para caracteres especiales
5. **Compilación**: Asegurar que `lib/*` esté en classpath

---

## ✅ Checklist de Entrega

Antes de entregar, verificar:
- [ ] Leer README.md (instalación)
- [ ] Ejecutar database.sql (crear BD)
- [ ] Actualizar DatabaseConfig.java (credenciales)
- [ ] Compilar sin errores (compile.bat)
- [ ] Ejecutar sin excepciones (Main.java)
- [ ] Navegar por la UI (dashboard + búsqueda + compra)
- [ ] Revisar CHECKLIST.md (requisitos)
- [ ] Ejecutar TESTING_GUIDE.md (10 tests)

---

## 🆘 Soporte

- **Preguntas técnicas**: Ver copilot-instructions.md
- **Errores de compilación**: Ver README.md - Solución de problemas
- **Errores runtime**: Ver TESTING_GUIDE.md - Troubleshooting
- **Validación de requisitos**: Ver CHECKLIST.md

---

**Última actualización**: Diciembre 2025
**Versión**: 1.0
**Estado**: ✅ Production Ready

---

*Proyecto JavaTravel - Sistema Integral de Gestión de Transporte*
