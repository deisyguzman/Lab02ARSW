# Parte I — Programa PrimeFinder con sincronización wait/notify

## Diseño de Sincronización

### Componentes del Sistema

1. **Monitor Compartido (Object)**
   - Un único objeto `Object` compartido por todos los hilos trabajadores
   - Usado como lock para las operaciones `wait()` y `notifyAll()`
   - Garantiza que todos los hilos sincronicen sobre el mismo monitor

2. **Contador AtomicInteger**
   - Contador thread-safe de números primos encontrados
   - Permite incrementos atómicos sin necesidad de sincronización explícita
   - Lectura consistente desde cualquier hilo

3. **Flags Volatile**
   - `volatile boolean paused`: indica si el worker debe pausarse
   - `volatile boolean stopped`: indica si el worker debe detenerse
   - La visibilidad entre hilos está garantizada por `volatile`

### Mecanismo de Pausa/Reanudación

```
┌─────────────────────────────────────────────────────────────┐
│                     Thread Principal                         │
│  1. Establece paused = true en cada worker                  │
│  2. Espera 100ms (tiempo de gracia)                         │
│  3. Lee estadísticas (primesFound.get())                    │
│  4. Espera ENTER del usuario (sin busy-wait)                │
│  5. Llama resumeWorker() que hace notifyAll()               │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ notifyAll()
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    Workers (N threads)                       │
│  for (num in range):                                         │
│    synchronized (monitor):                                   │
│      while (paused && !stopped):                            │
│        monitor.wait()  ← Libera el lock, NO consume CPU     │
│    # Al despertar, re-adquiere lock y verifica condición    │
│    if isPrime(num): primesFound.increment()                 │
└─────────────────────────────────────────────────────────────┘
```

### Prevención de Lost Wakeups

**Problema**: Un hilo puede perder una señal de `notify()` si no está en `wait()` aún.

**Solución implementada**:

1. **Uso de `while` en lugar de `if`**:
   ```java
   while (paused && !stopped) {
       monitor.wait();
   }
   ```
   - Al despertar, el hilo re-verifica la condición
   - Si `paused` es aún `true`, vuelve a esperar
   - Protege contra despertar espurios

2. **`notifyAll()` en lugar de `notify()`**:
   ```java
   monitor.notifyAll(); // Despierta TODOS los hilos en espera
   ```
   - Garantiza que ningún hilo se quede dormido
   - Todos los workers se despiertan simultáneamente

3. **Orden de operaciones**:
   ```java
   // Thread principal:
   paused = true;        // 1. Establecer flag (volatile)
   Thread.sleep(100);     // 2. Dar tiempo a entrar en wait()
   // Mostrar estadísticas
   paused = false;        // 3. Cambiar flag antes de notificar
   notifyAll();          // 4. Despertar hilos
   ```

### Ausencia de Busy-Waiting

❌ **MAL** (busy-wait consume CPU):
```java
while (paused) {
    // Bucle activo: consume CPU constantemente
}
```

✅ **BIEN** (wait libera CPU):
```java
synchronized (monitor) {
    while (paused && !stopped) {
        monitor.wait(); // Libera lock y CPU
    }
}
```

### Regiones Críticas

Solo hay una región crítica por iteración en cada worker:

```java
synchronized (monitor) {
    while (paused && !stopped) {
        monitor.wait();
    }
}
// El resto del trabajo (isPrime, increment) NO está sincronizado
```

**Justificación**:
- La verificación de pausa es rápida
- El cálculo de primos (costoso) se hace FUERA del bloque sincronizado
- `AtomicInteger.incrementAndGet()` es thread-safe sin lock explícito

### Flujo de Ejecución

1. **Inicio**: Se crean N workers, cada uno con un rango del 1 al 10,000,000
2. **Trabajo**: Cada worker busca primos en su rango
3. **Pausa periódica** (cada 5 segundos):
   - Thread principal establece `paused = true` en todos
   - Workers entran en `wait()` en el próximo ciclo
   - Se muestran estadísticas
   - Se espera ENTER del usuario
4. **Reanudación**:
   - Thread principal establece `paused = false`
   - Llama `notifyAll()` para despertar a todos
   - Workers continúan desde donde quedaron
5. **Finalización**: Cuando todos los workers terminan su rango

## Ejecución

Para ejecutar el programa PrimeFinder:

```bash
# Compilar
mvn clean compile

# Ejecutar Parte I
mvn exec:java -Dexec.mainClass="co.eci.primefinder.PrimeFinder"
```

## Parámetros Configurables

En la clase `PrimeFinder.java`:

- `RANGE_START`: Inicio del rango de búsqueda (default: 1)
- `RANGE_END`: Fin del rango (default: 10,000,000)
- `NUM_THREADS`: Número de workers (default: 4)
- `PAUSE_INTERVAL_MS`: Intervalo de pausa en milisegundos (default: 5000)

## Observaciones

### Ventajas del diseño

1. **Sin consumo innecesario de CPU**: `wait()` libera recursos
2. **Escalable**: Funciona con cualquier número de workers
3. **Robusto**: Previene lost wakeups con `while + notifyAll()`
4. **Simple**: Un solo monitor para toda la sincronización

### Consideraciones

- El tiempo de gracia de 100ms asegura que los workers entren en `wait()` antes de mostrar estadísticas
- El uso de `volatile` garantiza visibilidad de flags entre hilos
- `AtomicInteger` evita sincronización adicional en el contador

## Respuesta a Preguntas del Laboratorio

**¿Qué lock se usa?**
- Un objeto `Object` compartido usado como monitor en `synchronized`

**¿Qué condición se evalúa?**
- `while (paused && !stopped)` — espera mientras esté pausado y no detenido

**¿Cómo se evitan lost wakeups?**
- Usando `while` en lugar de `if` para re-verificar la condición
- Usando `notifyAll()` para despertar a todos los hilos
- Estableciendo el flag `paused = false` ANTES de llamar `notifyAll()`
