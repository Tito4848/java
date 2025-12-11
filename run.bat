@echo off
REM Script para ejecutar JavaTravel
REM Requiere: bin\ compilado, lib\*.jar disponibles

cd /d "%~dp0"

echo ========================================
echo JavaTravel - Iniciando aplicacion
echo ========================================
echo.

java -cp "bin;lib/*" com.javatravel.Main

if %errorlevel% neq 0 (
    echo.
    echo Error al ejecutar la aplicacion
    echo Verifica que todos los .jar esten en lib/
    pause
)
