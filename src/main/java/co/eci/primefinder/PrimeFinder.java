package co.eci.primefinder;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Programa principal para la búsqueda concurrente de números primos.
 * 
 * Implementa sincronización con wait/notify para pausar y reanudar
 * hilos trabajadores periódicamente, mostrando el progreso.
 * 
 * Diseño de sincronización:
 * - Monitor compartido (Object): usado como lock para wait/notify
 * - AtomicInteger: contador thread-safe de primos encontrados
 * - volatile boolean: flags de estado (paused, stopped)
 * 
 * Evita lost wakeups usando:
 * - while (paused && !stopped) antes del wait()
 * - notifyAll() en lugar de notify() para despertar todos los hilos
 */
public class PrimeFinder {
    
    private static final long RANGE_START = 1;
    private static final long RANGE_END = 10_000_000; // 10 millones
    private static final int NUM_THREADS = 4;
    private static final long PAUSE_INTERVAL_MS = 5000; // Pausar cada 5 segundos
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   PRIME FINDER - Parte I Lab ARSW");
        System.out.println("========================================");
        System.out.println("Buscando primos de " + RANGE_START + " a " + RANGE_END);
        System.out.println("Usando " + NUM_THREADS + " hilos");
        System.out.println("Pausa cada " + PAUSE_INTERVAL_MS + " ms");
        System.out.println("========================================\n");
        
        // Monitor compartido para sincronización
        Object monitor = new Object();
        
        // Contador compartido de primos (thread-safe)
        AtomicInteger primesFound = new AtomicInteger(0);
        
        // Crear hilos trabajadores
        List<PrimeFinderWorker> workers = createWorkers(monitor, primesFound);
        
        // Iniciar todos los hilos
        long startTime = System.currentTimeMillis();
        for (PrimeFinderWorker worker : workers) {
            worker.start();
        }
        
        // Thread de control que pausa periódicamente
        try (Scanner scanner = new Scanner(System.in)) {
            while (anyWorkerAlive(workers)) {
                // Esperar el intervalo de pausa
                Thread.sleep(PAUSE_INTERVAL_MS);
                
                // Pausar todos los trabajadores
                System.out.println("\n⏸️  PAUSANDO hilos trabajadores...");
                for (PrimeFinderWorker worker : workers) {
                    worker.pauseWorker();
                }
                
                // Esperar un momento para que todos los hilos entren en wait()
                Thread.sleep(100);
                
                // Mostrar estadísticas
                int currentPrimes = primesFound.get();
                long elapsedTime = System.currentTimeMillis() - startTime;
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("📊 ESTADÍSTICAS:");
                System.out.println("   Números primos encontrados: " + currentPrimes);
                System.out.println("   Tiempo transcurrido: " + (elapsedTime / 1000.0) + " segundos");
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("\nPresiona ENTER para continuar...");
                
                // Esperar ENTER del usuario (bloquea sin busy-wait)
                scanner.nextLine();
                
                // Reanudar todos los trabajadores
                System.out.println("▶️  REANUDANDO hilos trabajadores...\n");
                for (PrimeFinderWorker worker : workers) {
                    worker.resumeWorker();
                }
            }
        } catch (InterruptedException e) {
            System.err.println("Thread principal interrumpido");
            Thread.currentThread().interrupt();
        }
        
        // Esperar a que todos los hilos terminen
        for (PrimeFinderWorker worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Resultados finales
        long totalTime = System.currentTimeMillis() - startTime;
        System.out.println("\n========================================");
        System.out.println("   RESULTADOS FINALES");
        System.out.println("========================================");
        System.out.println("Total de primos encontrados: " + primesFound.get());
        System.out.println("Tiempo total: " + (totalTime / 1000.0) + " segundos");
        System.out.println("========================================");
    }
    
    /**
     * Crea la lista de workers dividiendo el rango entre ellos.
     */
    private static List<PrimeFinderWorker> createWorkers(Object monitor, 
                                                          AtomicInteger primesFound) {
        List<PrimeFinderWorker> workers = new ArrayList<>();
        long rangeSize = (RANGE_END - RANGE_START + 1) / NUM_THREADS;
        
        for (int i = 0; i < NUM_THREADS; i++) {
            long start = RANGE_START + (i * rangeSize);
            long end = (i == NUM_THREADS - 1) ? RANGE_END : start + rangeSize - 1;
            
            PrimeFinderWorker worker = new PrimeFinderWorker(
                "Worker-" + i, start, end, primesFound, monitor
            );
            workers.add(worker);
        }
        
        return workers;
    }
    
    /**
     * Verifica si algún worker sigue vivo.
     */
    private static boolean anyWorkerAlive(List<PrimeFinderWorker> workers) {
        for (PrimeFinderWorker worker : workers) {
            if (worker.isAlive()) {
                return true;
            }
        }
        return false;
    }
}
