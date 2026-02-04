@echo off
REM Script para ejecutar PrimeFinder - Parte I del Lab ARSW

cd /d "%~dp0"

echo ========================================
echo    EJECUTANDO PRIMEFINDER - PARTE I
echo ========================================
echo.
echo Este programa busca numeros primos usando 4 hilos.
echo Se pausara cada 5 segundos para mostrar el progreso.
echo Presiona ENTER en cada pausa para continuar.
echo.
echo NOTA: Para una demo rapida, puedes presionar Ctrl+C
echo       para detener el programa en cualquier momento.
echo.
pause

java -cp target\classes co.eci.primefinder.PrimeFinder
