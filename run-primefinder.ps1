# Script PowerShell para ejecutar PrimeFinder - Parte I del Lab ARSW

Set-Location "c:\Universidad temp\Lab02ARSW\Lab_SnakeRace-Java21"

Write-Host "========================================"
Write-Host "   EJECUTANDO PRIMEFINDER - PARTE I"
Write-Host "========================================"
Write-Host ""
Write-Host "Este programa busca números primos usando 4 hilos."
Write-Host "Se pausará cada 5 segundos para mostrar el progreso."
Write-Host "Presiona ENTER en cada pausa para continuar."
Write-Host ""
Write-Host "NOTA: Para una demo rápida, puedes presionar Ctrl+C"
Write-Host "      para detener el programa en cualquier momento."
Write-Host ""
Read-Host "Presiona ENTER para comenzar"

java -cp "target\classes" co.eci.primefinder.PrimeFinder
