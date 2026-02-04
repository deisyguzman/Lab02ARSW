package co.eci.primefinder;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Worker thread que busca números primos en un rango específico.
 * Implementa sincronización con wait/notify para pausar/reanudar.
 */
public class PrimeFinderWorker extends Thread {
    
    private final long start;
    private final long end;
    private final AtomicInteger primesFound;
    private final Object monitor;
    private volatile boolean paused;
    private volatile boolean stopped;
    
    /**
     * Constructor del worker.
     * 
     * @param name Nombre del hilo
     * @param start Inicio del rango de búsqueda
     * @param end Fin del rango de búsqueda
     * @param primesFound Contador compartido de primos encontrados
     * @param monitor Monitor compartido para sincronización
     */
    public PrimeFinderWorker(String name, long start, long end, 
                             AtomicInteger primesFound, Object monitor) {
        super(name);
        this.start = start;
        this.end = end;
        this.primesFound = primesFound;
        this.monitor = monitor;
        this.paused = false;
        this.stopped = false;
    }
    
    @Override
    public void run() {
        for (long num = start; num <= end && !stopped; num++) {
            // Verificar si debe pausarse (sin busy-waiting)
            synchronized (monitor) {
                while (paused && !stopped) {
                    try {
                        monitor.wait(); // Espera sin consumir CPU
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
            
            if (stopped) {
                break;
            }
            
            // Buscar primos
            if (isPrime(num)) {
                primesFound.incrementAndGet();
            }
        }
    }
    
    /**
     * Pausa el hilo trabajador.
     */
    public void pauseWorker() {
        paused = true;
    }
    
    /**
     * Reanuda el hilo trabajador.
     */
    public void resumeWorker() {
        synchronized (monitor) {
            paused = false;
            monitor.notifyAll(); // Despertar todos los hilos en espera
        }
    }
    
    /**
     * Detiene el hilo trabajador.
     */
    public void stopWorker() {
        stopped = true;
        resumeWorker(); // Despertar si está en espera
    }
    
    /**
     * Verifica si un número es primo.
     * 
     * @param n Número a verificar
     * @return true si es primo, false en caso contrario
     */
    private boolean isPrime(long n) {
        if (n <= 1) {
            return false;
        }
        if (n <= 3) {
            return true;
        }
        if (n % 2 == 0 || n % 3 == 0) {
            return false;
        }
        
        // Verificar divisores hasta sqrt(n)
        for (long i = 5; i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) {
                return false;
            }
        }
        
        return true;
    }
}
