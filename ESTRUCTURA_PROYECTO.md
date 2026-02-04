# 📦 ESTRUCTURA DEL PROYECTO - PARTE I COMPLETADA

```
Lab_SnakeRace-Java21/
│
├── 📄 README.md                          ← Actualizado con Parte I ✅
├── 📄 LICENSE
├── 📄 pom.xml
│
├── 📂 src/
│   └── 📂 main/
│       └── 📂 java/
│           └── 📂 co/
│               └── 📂 eci/
│                   ├── 📂 snake/                    ← Parte II (pendiente)
│                   │   ├── 📂 app/
│                   │   ├── 📂 concurrency/
│                   │   ├── 📂 core/
│                   │   └── 📂 ui/
│                   │
│                   └── 📂 primefinder/              ← ✅ PARTE I COMPLETADA
│                       ├── 📄 PrimeFinder.java
│                       └── 📄 PrimeFinderWorker.java
│
├── 📂 target/
│   └── 📂 classes/
│       └── 📂 co/
│           └── 📂 eci/
│               └── 📂 primefinder/
│                   ├── PrimeFinder.class            ← Compilado ✅
│                   └── PrimeFinderWorker.class      ← Compilado ✅
│
├── 📄 PARTE_I_PRIMEFINDER.md            ← Documentación técnica ✅
├── 📄 PARTE_I_RESUMEN_EJECUTIVO.md      ← Resumen para entrega ✅
├── 📄 PRUEBAS_PARTE_I.md                ← Instrucciones de prueba ✅
├── 📄 ESTRUCTURA_PROYECTO.md            ← Este archivo
│
└── 🔧 Scripts de ejecución:
    ├── run-primefinder.bat              ← Windows CMD ✅
    └── run-primefinder.ps1              ← Windows PowerShell ✅
```

---

## 📚 Guía de Navegación

### Para ejecutar el programa:

1. **Opción rápida** (scripts):
   ```powershell
   .\run-primefinder.ps1
   ```

2. **Opción manual**:
   ```powershell
   javac -d target/classes src/main/java/co/eci/primefinder/*.java
   java -cp target/classes co.eci.primefinder.PrimeFinder
   ```

### Para leer la documentación:

| Archivo | Contenido | Audiencia |
|---------|-----------|-----------|
| `README.md` | Descripción general del laboratorio | Todos |
| `PARTE_I_PRIMEFINDER.md` | Diseño técnico detallado | Evaluador técnico |
| `PARTE_I_RESUMEN_EJECUTIVO.md` | Resumen ejecutivo completo | Profesor |
| `PRUEBAS_PARTE_I.md` | Instrucciones de prueba | Estudiante/Evaluador |
| `ESTRUCTURA_PROYECTO.md` | Este archivo | Orientación |

---

## ✅ Checklist de Entregables

### Código Fuente

- [x] `PrimeFinder.java` — Clase principal
- [x] `PrimeFinderWorker.java` — Hilos trabajadores
- [x] Ambos archivos compilables sin errores
- [x] Código bien comentado con Javadoc

### Funcionalidad

- [x] Búsqueda de primos con N hilos
- [x] Pausa periódica cada T milisegundos
- [x] Muestra estadísticas en cada pausa
- [x] Espera ENTER del usuario
- [x] Reanuda todos los hilos correctamente

### Sincronización

- [x] Usa `synchronized` con monitor compartido
- [x] Usa `wait()` para suspender hilos
- [x] Usa `notifyAll()` para reanudar
- [x] Previene lost wakeups con `while + notifyAll()`
- [x] Sin busy-waiting (CPU baja en pausa)

### Documentación

- [x] Diseño de sincronización explicado
- [x] Respuestas a preguntas del laboratorio:
  - ¿Qué lock? → Object compartido
  - ¿Qué condición? → `while (paused && !stopped)`
  - ¿Cómo evitar lost wakeups? → `while + notifyAll()`
- [x] Diagramas de flujo y componentes
- [x] Instrucciones de ejecución
- [x] Instrucciones de prueba

### Scripts y Utilidades

- [x] `run-primefinder.bat` — Script Windows CMD
- [x] `run-primefinder.ps1` — Script PowerShell
- [x] README actualizado con instrucciones

---

## 🎯 Estado del Laboratorio

| Parte | Estado | Archivos | Notas |
|-------|--------|----------|-------|
| **Parte I** | ✅ **COMPLETADA** | 2 clases Java, 5 docs | PrimeFinder funcionando |
| **Parte II** | ⏳ Pendiente | Snake Race | Condiciones de carrera, UI |

---

## 📋 Próximos Pasos (Parte II)

Para completar el laboratorio, la Parte II requiere:

1. **Análisis de concurrencia**:
   - Identificar data races en Snake Race
   - Documentar colecciones no seguras
   - Detectar esperas activas

2. **Correcciones**:
   - Proteger regiones críticas
   - Eliminar busy-waiting
   - Usar colecciones thread-safe

3. **UI con control**:
   - Implementar Pausar/Reanudar
   - Mostrar estadísticas consistentes
   - Serpiente más larga / peor serpiente

4. **Robustez**:
   - Probar con N alto (20+ serpientes)
   - Sin excepciones de concurrencia
   - Sin deadlocks

---

## 💡 Tips para la Parte II

### Patrones útiles de la Parte I

El diseño de sincronización de PrimeFinder puede reutilizarse en Snake Race:

```java
// ✅ Patrón de pausa/reanudación
synchronized (monitor) {
    while (paused && !stopped) {
        monitor.wait();
    }
}

// ✅ Patrón de notificación
synchronized (monitor) {
    paused = false;
    monitor.notifyAll();
}

// ✅ Uso de AtomicInteger para contadores
AtomicInteger score = new AtomicInteger(0);
score.incrementAndGet();

// ✅ Flags volatile para señales
volatile boolean running = true;
```

### Colecciones thread-safe

Para Snake Race, considerar:

```java
// En lugar de ArrayList
List<Snake> snakes = Collections.synchronizedList(new ArrayList<>());

// O mejor aún
List<Snake> snakes = new CopyOnWriteArrayList<>();

// Para mapas
Map<Position, Item> items = new ConcurrentHashMap<>();
```

### GameClock en Snake Race

Ya existe un `GameClock` con métodos `pause()` y `resume()`. 
Verificar su implementación y sincronizar con los `SnakeRunner` threads.

---

## 📞 Soporte

Si encuentras problemas:

1. **Compilación**: Ver [PRUEBAS_PARTE_I.md](PRUEBAS_PARTE_I.md) → Troubleshooting
2. **Ejecución**: Verificar Java 21 con `java -version`
3. **Sincronización**: Revisar [PARTE_I_PRIMEFINDER.md](PARTE_I_PRIMEFINDER.md) → Diseño
4. **Conceptos**: Ver comentarios en el código fuente

---

## 🏆 Resumen

**Parte I: ✅ COMPLETADA Y DOCUMENTADA**

- ✅ Código funcional con sincronización wait/notify
- ✅ Sin busy-waiting, sin lost wakeups
- ✅ Documentación completa y detallada
- ✅ Scripts de ejecución listos
- ✅ Instrucciones de prueba incluidas

**Listo para entregar y evaluar** 🎓

---

*Creado: Febrero 3, 2026*  
*Laboratorio ARSW #2 - Snake Race*  
*Escuela Colombiana de Ingeniería*
