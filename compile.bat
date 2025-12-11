@echo off
REM Script de compilación para JavaTravel
REM Requiere: JDK 11+, MySQL Connector JAR en lib/

echo ========================================
echo JavaTravel - Build Script
echo ========================================
echo.

REM Crear directorio de salida
if not exist bin mkdir bin

REM Compilar todos los archivos Java
echo Compilando archivos Java...
javac -cp "lib/*;src" -d bin src\com\javatravel\**\*.java
if %errorlevel% neq 0 (
    echo Error durante la compilación. Verifica los JDBC drivers en lib/
    pause
    exit /b 1
)

echo.
echo ✓ Compilación exitosa
echo.

REM Crear archivo JAR
echo Creando archivo JAR...
jar cvfe JavaTravel.jar com.javatravel.Main -C bin com > nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ JAR creado: JavaTravel.jar
) else (
    echo ⚠ Advertencia al crear JAR (optional)
)

echo.
echo ========================================
echo Compilación completada.
echo Para ejecutar:
echo   - IDE: Run botón verde o Shift+F10
echo   - CMD: java -cp "bin;lib/*" com.javatravel.Main
echo ========================================
pause
