# 🧪 INSTRUCCIONES DE PRUEBA - PARTE I

## ✅ Verificación de la Instalación

### 1. Verificar Java 21

```powershell
java -version
```

**Salida esperada**:
```
java version "21.0.x" ...
Java(TM) SE Runtime Environment ...
```

### 2. Verificar archivos fuente

```powershell
Get-ChildItem src\main\java\co\eci\primefinder
```

**Archivos esperados**:
- `PrimeFinder.java`
- `PrimeFinderWorker.java`

### 3. Compilar el proyecto

```powershell
# Crear directorio target si no existe
if (-not (Test-Path "target\classes")) { 
    New-Item -ItemType Directory -Path "target\classes" -Force 
}

# Compilar
javac -d target/classes -encoding UTF-8 src/main/java/co/eci/primefinder/*.java
```

**Salida esperada**: Sin errores

### 4. Verificar compilación

```powershell
Get-ChildItem target\classes\co\eci\primefinder
```

**Archivos esperados**:
- `PrimeFinder.class`
- `PrimeFinderWorker.class`

---

## 🎯 Pruebas Funcionales

### Prueba 1: Ejecución Básica

**Objetivo**: Verificar que el programa inicia y pausa correctamente

**Comandos**:
```powershell
java -cp target\classes co.eci.primefinder.PrimeFinder
```

**Comportamiento esperado**:
1. El programa muestra el banner inicial
2. Los hilos comienzan a buscar primos
3. Después de ~5 segundos, se pausa automáticamente
4. Se muestran estadísticas (primos encontrados, tiempo)
5. El programa espera ENTER
6. Al presionar ENTER, los hilos se reanudan
7. El ciclo se repite hasta completar

**Criterios de éxito**:
- ✅ No hay excepciones
- ✅ Los números de primos aumentan en cada pausa
- ✅ El programa responde a ENTER
- ✅ Los hilos se reanudan correctamente

---

### Prueba 2: Verificación de Wait/Notify

**Objetivo**: Confirmar que no hay busy-waiting

**Método**: Monitorear el uso de CPU

1. **Iniciar el programa**:
```powershell
java -cp target\classes co.eci.primefinder.PrimeFinder
```

2. **Esperar a la primera pausa** (5 segundos)

3. **Abrir Administrador de Tareas** (Ctrl+Shift+Esc)

4. **Observar el proceso Java**:
   - Durante búsqueda activa: CPU ~25-100% (dependiendo de cores)
   - Durante pausa (esperando ENTER): CPU ~0-1%

**Criterios de éxito**:
- ✅ CPU baja durante la pausa (indica `wait()` funciona)
- ✅ CPU alta durante búsqueda (indica trabajo real)

---

### Prueba 3: Sincronización Multi-hilo

**Objetivo**: Verificar que múltiples hilos se sincronizan correctamente

**Pasos**:
1. Ejecutar el programa
2. En cada pausa, observar el contador de primos
3. Verificar que el contador es **consistente** (no salta atrás)

**Criterios de éxito**:
- ✅ El contador solo aumenta, nunca disminuye
- ✅ No hay lecturas inconsistentes
- ✅ Los 4 workers se pausan y reanudan juntos

---

### Prueba 4: Terminación Limpia

**Objetivo**: Verificar que el programa termina sin errores

**Pasos**:
1. Ejecutar el programa
2. Dejar que complete todo el rango (puede tomar ~1 minuto)
3. Observar los resultados finales

**Comportamiento esperado**:
```
========================================
   RESULTADOS FINALES
========================================
Total de primos encontrados: 664579
Tiempo total: XX.XXX segundos
========================================
```

**Criterios de éxito**:
- ✅ El número de primos es correcto (~664,579 primos hasta 10 millones)
- ✅ No hay excepciones al finalizar
- ✅ Todos los hilos terminan limpiamente

---

### Prueba 5: Interrupción con Ctrl+C

**Objetivo**: Verificar comportamiento al interrumpir

**Pasos**:
1. Ejecutar el programa
2. Esperar a una pausa
3. Presionar **Ctrl+C** para interrumpir

**Comportamiento esperado**:
- El programa termina inmediatamente
- Puede mostrar "Thread principal interrumpido" (esto es OK)

**Criterios de éxito**:
- ✅ El programa termina sin colgar
- ✅ No hay deadlock

---

## 🔬 Pruebas Avanzadas (Opcional)

### Prueba 6: Modificar Parámetros

Editar `PrimeFinder.java` línea 20-23:

```java
// Prueba rápida
private static final long RANGE_END = 100_000;      // Reducir rango
private static final int NUM_THREADS = 2;            // Menos hilos
private static final long PAUSE_INTERVAL_MS = 2000;  // Pausar cada 2 seg
```

Recompilar y ejecutar:
```powershell
javac -d target/classes -encoding UTF-8 src/main/java/co/eci/primefinder/*.java
java -cp target\classes co.eci.primefinder.PrimeFinder
```

**Resultado esperado**: Termina en ~5-10 segundos

---

### Prueba 7: Stress Test (Muchos Hilos)

```java
private static final long RANGE_END = 50_000_000;
private static final int NUM_THREADS = 16;  // Alto paralelismo
```

**Criterios de éxito**:
- ✅ No hay ConcurrentModificationException
- ✅ No hay deadlocks
- ✅ Todos los hilos se sincronizan correctamente

---

## 📊 Checklist de Entregables

Antes de entregar, verificar:

- [ ] ✅ `PrimeFinder.java` compila sin errores
- [ ] ✅ `PrimeFinderWorker.java` compila sin errores
- [ ] ✅ El programa se ejecuta correctamente
- [ ] ✅ Se pausa cada 5 segundos
- [ ] ✅ Muestra estadísticas en cada pausa
- [ ] ✅ Espera ENTER para reanudar
- [ ] ✅ No hay busy-waiting (CPU baja en pausa)
- [ ] ✅ Los hilos se sincronizan correctamente
- [ ] ✅ El programa termina limpiamente
- [ ] ✅ Documentación completa en `PARTE_I_PRIMEFINDER.md`
- [ ] ✅ Resumen ejecutivo en `PARTE_I_RESUMEN_EJECUTIVO.md`
- [ ] ✅ README.md actualizado con instrucciones

---

## 🐛 Troubleshooting

### Problema: "El término 'mvn' no se reconoce"

**Solución**: Usar compilación directa con `javac`/`java`:
```powershell
javac -d target/classes -encoding UTF-8 src/main/java/co/eci/primefinder/*.java
java -cp target\classes co.eci.primefinder.PrimeFinder
```

### Problema: "Error: no se ha encontrado o cargado la clase principal"

**Solución**: Verificar que el classpath es correcto:
```powershell
# Verificar que los .class existen
Get-ChildItem target\classes\co\eci\primefinder

# Usar ruta absoluta
java -cp "C:\Universidad temp\Lab02ARSW\Lab_SnakeRace-Java21\target\classes" co.eci.primefinder.PrimeFinder
```

### Problema: Caracteres extraños en la salida

**Solución**: Cambiar encoding de PowerShell:
```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
java -cp target\classes co.eci.primefinder.PrimeFinder
```

### Problema: El programa no pausa

**Solución**: Verificar que los parámetros son correctos:
- `PAUSE_INTERVAL_MS` debe ser > 0
- Los workers deben estar vivos (verificar con logs)

---

## ✅ Criterios de Aceptación

La Parte I está completa cuando:

1. **Funcionalidad**:
   - ✅ Los hilos se pausen periódicamente
   - ✅ Se muestren estadísticas
   - ✅ El programa espere ENTER
   - ✅ Los hilos se reanuden correctamente

2. **Sincronización**:
   - ✅ Usa `synchronized`, `wait()`, `notifyAll()`
   - ✅ No hay busy-waiting
   - ✅ Previene lost wakeups

3. **Documentación**:
   - ✅ Código bien comentado
   - ✅ Diseño de sincronización explicado
   - ✅ Respuestas a preguntas del laboratorio

4. **Calidad**:
   - ✅ No hay warnings de compilación
   - ✅ Código limpio y legible
   - ✅ Sin excepciones en tiempo de ejecución

---

**Fin de Instrucciones de Prueba**
